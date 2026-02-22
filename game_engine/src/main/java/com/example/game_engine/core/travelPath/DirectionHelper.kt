package com.example.game_engine.core.travelPath

import com.example.game_engine.objects.Actor
import com.example.game_engine.objects.BaseObject
import com.example.game_engine.objects.Battle
import com.example.game_engine.objects.support.DirectionToTarget
import com.example.game_engine.objects.support.ShootDirection
import com.example.game_engine.objects.support.Step
import com.example.game_engine.objects.support.StringDirection
import javax.inject.Inject
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sqrt

class DirectionHelper @Inject constructor() {

    fun getShootDirection(
        attacker: BaseObject,
        targetPosition: Step,
    ): ShootDirection {
        val attackerPosition = Step(attacker.x, attacker.y)

        val vectorDirection = Step(
            x = attackerPosition.x - targetPosition.x,
            y = attackerPosition.y - targetPosition.y
        )

        val angle = kotlin.math.atan((vectorDirection.y / vectorDirection.x).toDouble())
        val angleDegrees = Math.toDegrees(angle)
        val length = sqrt((vectorDirection.x).pow(2) + (vectorDirection.y).pow(2))

        val direction = if (angle > 0) {
            onPositiveAngle(vectorDirection, angleDegrees)
        } else {
            onNegativeAngle(vectorDirection, angleDegrees)
        }
        direction.lengthToTarget = length

        return direction
    }

    private fun onPositiveAngle(vectorDirection: Step, angleDegrees: Double): ShootDirection {
        val direction = ShootDirection()

        if (vectorDirection.x < 0) {
            direction.cornerDegrees = angleDegrees.toFloat()

            direction.direction = when (abs(angleDegrees).toInt()) {
                in 0..15 -> StringDirection.RIGHT
                in 15..60 -> StringDirection.RIGHT_DOWN
                else -> StringDirection.DOWN
            }
        } else {
            direction.cornerDegrees = 180 + angleDegrees.toFloat()

            direction.direction = when (abs(angleDegrees).toInt()) {
                in 0..15 -> StringDirection.LEFT
                in 15..60 -> StringDirection.LEFT_UP
                else -> StringDirection.UP
            }
        }
        return direction
    }

    private fun onNegativeAngle(vectorDirection: Step, angleDegrees: Double): ShootDirection {
        val direction = ShootDirection()

        if (vectorDirection.x < 0) {
            direction.cornerDegrees = angleDegrees.toFloat()

            direction.direction = when (abs(angleDegrees).toInt()) {
                in 0..15 -> StringDirection.RIGHT
                in 15..60 -> StringDirection.RIGHT_UP
                else -> StringDirection.UP
            }
        } else {
            direction.cornerDegrees = 180 + angleDegrees.toFloat()

            direction.direction = when (abs(angleDegrees).toInt()) {
                in 0..15 -> StringDirection.LEFT
                in 15..60 -> StringDirection.LEFT_DOWN
                else -> StringDirection.DOWN
            }
        }
        return direction
    }

    fun getSupportDirection(
        startPosition: Step,
        avoidDest: Step
    ): DirectionToTarget {

        return when {
            startPosition.x - avoidDest.x > 0 -> toLeft(startPosition.y, avoidDest)
            startPosition.x - avoidDest.x < 0 -> toRight(startPosition.y, avoidDest)
            else -> DirectionToTarget.STOP
        }
    }

    fun setDirectionToTarget(enemy: Actor, startPosition: Step? = null, avoidDest: Step? = null) {
        var enemyCenterX = enemy.x
        var enemyCenterY = enemy.y
        var enemyDestination = enemy.destination

        startPosition?.let { isStartPosition ->
            enemyCenterX = isStartPosition.x
            enemyCenterY = isStartPosition.y
        }
        avoidDest?.let { isAvoidDest ->
            enemyDestination = isAvoidDest
        }

        enemy.directionToTarget = when {
            enemyCenterX - enemyDestination.x > 0 -> toLeft(enemyCenterY, enemyDestination)
            enemyCenterX - enemyDestination.x < 0 -> toRight(enemyCenterY, enemyDestination)
            else -> DirectionToTarget.STOP
        }
    }

    private fun toLeft(enemyCenterY: Float, enemyDestination: Step): DirectionToTarget {
        return when {
            enemyCenterY - enemyDestination.y > 0 -> DirectionToTarget.LEFT_UP
            enemyCenterY - enemyDestination.y < 0 -> DirectionToTarget.LEFT_DOWN
            else -> DirectionToTarget.STOP
        }
    }

    private fun toRight(enemyCenterY: Float, enemyDestination: Step): DirectionToTarget {
        return when {
            enemyCenterY - enemyDestination.y > 0 -> DirectionToTarget.RIGHT_UP
            enemyCenterY - enemyDestination.y < 0 -> DirectionToTarget.RIGHT_DOWN
            else -> DirectionToTarget.STOP
        }
    }

    @Synchronized
    fun getActualStep(item: BaseObject): Step {
        var step = Step(item.x, item.y)

        if (item is Battle) {
            item.path.lastOrNull()?.let {
                step = it
            }
        }
        return step

    }
}