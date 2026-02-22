package com.example.game_engine.core.travelPath

import com.example.core.gameConfig.GameConfig
import com.example.game_engine.objects.Actor
import com.example.game_engine.objects.support.DirectionToTarget
import com.example.game_engine.objects.support.Position
import com.example.game_engine.objects.support.Step
import javax.inject.Inject

class Stepper @Inject constructor(
    private val directionHelper: DirectionHelper,
) {

    fun setNextStep(enemy: Actor, avoidDest: Step? = null) {
        if (enemy.path.size > 800) {
            enemy.onAvoidDest = false
            enemy.isStuck = true
            enemy.reachDest = true
        }

        val previousStep = directionHelper.getActualStep(enemy)
        var enemyDestination = enemy.destination
        var directionToTarget = enemy.directionToTarget

        avoidDest?.let { isAvoidDest ->
            enemyDestination = isAvoidDest

            directionToTarget = directionHelper.getSupportDirection(previousStep, enemyDestination)
            println()
        }

        if (enemy.path.isNotEmpty()) {
            checkReachTarget(enemy, previousStep, avoidDest)
        }

        when (directionToTarget) {
            DirectionToTarget.LEFT_UP ->
                enemy.path.add(
                    Step(
                        x = if (checkReachX(enemyDestination, previousStep)) {
                            previousStep.x
                        } else {
                            previousStep.x - GameConfig.LENGTH_STEP_ENEMY
                        },
                        y = if (checkReachY(enemyDestination, previousStep)) {
                            previousStep.y
                        } else {
                            previousStep.y - GameConfig.LENGTH_STEP_ENEMY
                        },
                        directionMoving = Position.LEFT
                    )
                )

            DirectionToTarget.LEFT_DOWN -> enemy.path.add(
                Step(
                    x = if (checkReachX(enemyDestination, previousStep)) {
                        previousStep.x
                    } else {
                        previousStep.x - GameConfig.LENGTH_STEP_ENEMY
                    },
                    y = if (checkReachY(enemyDestination, previousStep)) {
                        previousStep.y
                    } else {
                        previousStep.y + GameConfig.LENGTH_STEP_ENEMY
                    },
                    directionMoving = Position.LEFT
                )
            )

            DirectionToTarget.RIGHT_UP -> enemy.path.add(
                Step(
                    x = if (checkReachX(enemyDestination, previousStep)) {
                        previousStep.x
                    } else {
                        previousStep.x + GameConfig.LENGTH_STEP_ENEMY
                    },
                    y = if (checkReachY(enemyDestination, previousStep)) {
                        previousStep.y
                    } else {
                        previousStep.y - GameConfig.LENGTH_STEP_ENEMY
                    },
                    directionMoving = Position.RIGHT
                )
            )

            DirectionToTarget.RIGHT_DOWN -> enemy.path.add(
                Step(
                    x = if (checkReachX(enemyDestination, previousStep)) {
                        previousStep.x
                    } else {
                        previousStep.x + GameConfig.LENGTH_STEP_ENEMY
                    },
                    y = if (checkReachY(enemyDestination, previousStep)) {
                        previousStep.y
                    } else {
                        previousStep.y + GameConfig.LENGTH_STEP_ENEMY
                    },
                    directionMoving = Position.RIGHT
                )
            )

            DirectionToTarget.REACH -> {
                enemy.reachDest = true
            }

            DirectionToTarget.STOP -> {
                enemy.reachDest = true
            }

        }
    }

    private fun checkReachX(
        destination: Step,
        currentPositionEnemy: Step
    ): Boolean {
        val startPointX = destination.x - GameConfig.LENGTH_STEP_ENEMY * 2
        val endPointX = destination.x + GameConfig.LENGTH_STEP_ENEMY * 2
        return currentPositionEnemy.x in startPointX..endPointX
    }

    private fun checkReachY(
        destination: Step,
        currentPositionEnemy: Step
    ): Boolean {
        val startPointY = destination.y - GameConfig.LENGTH_STEP_ENEMY * 2
        val endPointY = destination.y + GameConfig.LENGTH_STEP_ENEMY * 2
        return currentPositionEnemy.y in startPointY..endPointY
    }

    private fun checkReachTarget(
        enemy: Actor,
        currentPositionEnemy: Step,
        avoidDest: Step? = null
    ) {

        avoidDest?.let {
            val reachAvoidDestX = checkReachX(avoidDest, currentPositionEnemy)
            val reachAvoidDestY = checkReachY(avoidDest, currentPositionEnemy)

            if (reachAvoidDestX && reachAvoidDestY) {
                enemy.onAvoidDest = false
            }
        }

        val reachTargetX = checkReachX(enemy.destination, currentPositionEnemy)
        val reachTargetY = checkReachY(enemy.destination, currentPositionEnemy)

        if (reachTargetX) {
            println()
        }

        if (reachTargetY) {
            println()
        }

        if (reachTargetX && reachTargetY) {
            enemy.onAvoidDest = false
            enemy.reachDest = true
            enemy.directionToTarget = DirectionToTarget.REACH
        }
    }
}