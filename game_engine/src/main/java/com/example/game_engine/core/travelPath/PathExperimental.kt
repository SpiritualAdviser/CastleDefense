package com.example.game_engine.core.travelPath

import com.example.core.gameConfig.GameConfig
import com.example.game_engine.core.collisions.Collisions
import com.example.game_engine.objects.BaseObject
import com.example.game_engine.objects.Actor
import com.example.game_engine.objects.support.Corner
import com.example.game_engine.objects.support.RoundDirection
import com.example.game_engine.objects.support.Step
import com.example.game_engine.objects.support.VectorMove
import javax.inject.Inject
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

class PathExperimental @Inject constructor(
    private val directionHelper: DirectionHelper,
    private val collisions: Collisions,
    private val stepper: Stepper,
    private val travelTarget: TravelTarget
) {
    private lateinit var barriers: MutableList<Actor>

    fun addPath(
        target: Actor,
        enemy: Actor,
        dest: Step,
        free: Boolean = false,
        notChangeTargetId: Boolean = false,
        fields: MutableList<Actor>
    ) {
        barriers = fields
        val enemyPosition = directionHelper.getActualStep(enemy)
        travelTarget.addTarget(target, enemy, dest, notChangeTargetId)
        directionHelper.setDirectionToTarget(enemy, enemyPosition)

        if (free) {
            doFreeStepsOnAddDest(enemy)
        } else {
            buildPath(enemy)
        }
    }

    fun setPath(
        enemy: Actor,
        fields: MutableList<Actor>,
    ) {
        barriers = fields
        directionHelper.setDirectionToTarget(enemy)
        buildPath(enemy)
    }

    private fun buildPath(enemy: Actor) {

        while (!enemy.isStuck && !enemy.reachDest) {
            val vectorOption = lookAhead(enemy)

            if (vectorOption.freeDirection) {
                doFreeSteps(enemy, vectorOption)

            } else
                vectorOption.isBarrier?.let { isBarrier ->
                    enemy.path.lastOrNull()?.collideObjID = isBarrier.id

                    if (enemy.barrierPastId.contains(isBarrier.id)) {
                        stepBack(enemy, isBarrier.id)
                        findAvoidPath(enemy, vectorOption, true)
                    } else {
                        findAvoidPath(enemy, vectorOption, false)
                        enemy.barrierPastId.add(isBarrier.id)
                    }
                }
        }
    }

    private fun findAvoidPath(
        enemy: Actor,
        vectorOption: VectorMove,
        keepDirection: Boolean,
    ) {
        val freePath: MutableList<Step> = mutableListOf()

        if (keepDirection) {
            freePath.addAll(enemy.path)
            enemy.path = getAvoidPath(enemy, vectorOption, enemy.directionOnAvoid)
            if (enemy.isStuck) {
                enemy.path = freePath
                ignoreBarrier(enemy, vectorOption)
            }
            return
        }

        freePath.addAll(enemy.path)
        val clockPath = getAvoidPath(enemy, vectorOption, RoundDirection.CLOCK)

        enemy.path.clear()
        enemy.path.addAll(freePath)

        if (enemy.isStuck) {
            clockPath.clear()
            enemy.steps = 0
        }

        val resetVectorOption = lookAhead(enemy)
        val counterClockPath = getAvoidPath(enemy, resetVectorOption, RoundDirection.COUNTER_CLOCK)

        if (enemy.isStuck && clockPath.isEmpty()) {
            counterClockPath.clear()
            enemy.path.clear()
            enemy.path.addAll(freePath)
            ignoreBarrier(enemy, resetVectorOption)
        } else {

            enemy.path = if (clockPath.size > counterClockPath.size) {
                enemy.directionOnAvoid = RoundDirection.COUNTER_CLOCK
                counterClockPath

            } else {
                if (clockPath.isNotEmpty()) {
                    enemy.directionOnAvoid = RoundDirection.CLOCK
                    clockPath
                } else {
                    counterClockPath
                }
            }
        }
    }

    private fun ignoreBarrier(enemy: Actor, resetVectorOption: VectorMove) {
        resetVectorOption.dest = enemy.destination
        enemy.isStuck = false
        enemy.reachDest = false
        enemy.steps = 0
        doFreeSteps(enemy, resetVectorOption)
    }

    private fun getAvoidPath(
        enemy: Actor,
        vectorOption: VectorMove,
        clock: RoundDirection,
    ): MutableList<Step> {
        val path: MutableList<Step> = mutableListOf()
        enemy.reachDest = false
        enemy.isStuck = false

        onStack(enemy, vectorOption, clock)
        path.addAll(enemy.path)
        return path
    }

    private fun onStack(enemy: Actor, vectorOption: VectorMove, clock: RoundDirection) {
        canContinue(enemy)
        if (!canContinue(enemy)) {
            return
        }

        setNevAngle(vectorOption, clock)
        val newVector = lookAhead(enemy, vectorOption)

        if (newVector.freeDirection) {
            doFreeSteps(enemy, newVector)
            toRepeatOnAvoid(enemy, clock)
        } else {
            onStack(enemy, newVector, clock)
        }
    }

    private fun toRepeatOnAvoid(enemy: Actor, clock: RoundDirection) {
        val vectorToTarget = lookAhead(enemy)
        if (vectorToTarget.freeDirection) {

            return
        } else {
            onStack(enemy, vectorToTarget, clock)
        }
    }

    private fun setNevAngle(vectorOption: VectorMove, direction: RoundDirection) {
        var angle = vectorOption.angleToTarget.cornerDegrees
        vectorOption.angleToTarget.cornerRad
        vectorOption.angleToTarget.cornerRad = Math.toRadians(angle).toFloat()

        when (direction) {
            RoundDirection.COUNTER_CLOCK -> angle -= 10F
            RoundDirection.CLOCK -> angle += 10F
            RoundDirection.STOP -> angle -= 0F
        }
        vectorOption.angleToTarget.cornerRad = Math.toRadians(angle).toFloat()
        vectorOption.angleToTarget.cos = cos(Math.toRadians(angle)).toFloat()
        vectorOption.angleToTarget.sin = sin(Math.toRadians(angle)).toFloat()
    }

    private fun doFreeSteps(enemy: Actor, vectorOption: VectorMove? = null) {
        enemy.onAvoidDest = true
        val dest = vectorOption?.dest ?: enemy.destination

        while (!enemy.isStuck && !enemy.reachDest && enemy.onAvoidDest && canContinue(enemy)) {
            stepper.setNextStep(enemy, dest)
        }
    }

    private fun doFreeStepsOnAddDest(enemy: Actor) {
        while (!enemy.isStuck && !enemy.reachDest && canContinue(enemy)) {
            stepper.setNextStep(enemy)
        }
    }

    private fun canContinue(enemy: Actor): Boolean {
        return if (enemy.steps > 2000) {
            enemy.isStuck = true
            false
        } else {
            ++enemy.steps
            true
        }
    }

    private fun lookAhead(enemy: Actor, vectorOption: VectorMove? = null): VectorMove {

        val vectorToTarget = enemy.destination
        val vectorLength = vectorOption?.vectorLength ?: GameConfig.LENGTH_LOOK_AHEAD
        val currentEnemyStep =
            vectorOption?.currentEnemyStep ?: directionHelper.getActualStep(enemy)
        val angleToTarget =
            vectorOption?.angleToTarget ?: getAngleToTarget(currentEnemyStep, vectorToTarget)

        val dest = getNextStep(angleToTarget, currentEnemyStep)
        val isBarrier = checkBarrier(enemy, barriers, dest)

        return VectorMove(
            vectorLength,
            currentEnemyStep,
            angleToTarget,
            dest,
            isBarrier
        )
    }

    private fun getNextStep(
        angleToTarget: Corner,
        enemyStep: Step,
    ): Step {
//        1° = π/180 радиан ≈ 0.0174 рад

        var x = (GameConfig.LENGTH_LOOK_AHEAD * angleToTarget.cos) + enemyStep.x
        var y = (GameConfig.LENGTH_LOOK_AHEAD * angleToTarget.sin) + enemyStep.y

        return Step(x = x, y = y)
    }

    private fun getAngleToTarget(currentEnemyStep: Step, vectorToTarget: Step): Corner {
        val lengthToTarget = getRadius(currentEnemyStep, vectorToTarget)

        val angle =
            atan2(vectorToTarget.y - currentEnemyStep.y, vectorToTarget.x - currentEnemyStep.x)

        val cosCorner = (vectorToTarget.x - currentEnemyStep.x) / lengthToTarget
        val sinCorner = (vectorToTarget.y - currentEnemyStep.y) / lengthToTarget

        return Corner(cosCorner, sinCorner, angle, lengthToTarget)
    }

    private fun getRadius(currentEnemyStep: Step, vectorToTarget: Step): Float {
        val length = sqrt(
            ((vectorToTarget.x - currentEnemyStep.x).pow(2))
                    + ((vectorToTarget.y - currentEnemyStep.y).pow(2))
        )
        return length
    }

    @Synchronized
    private fun stepBack(enemy: Actor, barrierId: String) {

        val ind = enemy.path.indexOfFirst { barrierId == it.collideObjID }
        enemy.path = enemy.path.slice(0..ind).toMutableList()

        enemy.directionOnAvoid =
            if (enemy.directionOnAvoid == RoundDirection.CLOCK) {
                RoundDirection.COUNTER_CLOCK
            } else {
                RoundDirection.CLOCK
            }
    }

    @Synchronized
    private fun checkBarrier(
        enemy: Actor,
        fields: MutableList<Actor>,
        dest: Step? = null,
    ): BaseObject? {
        val actualStep = dest ?: directionHelper.getActualStep(enemy)

        val barrier: BaseObject? = fields.find {
            !it.onDestroy &&
                    collisions.checkCollisionRound(
                        enemy,
                        it,
                        actualStep.x,
                        actualStep.y,
                        useAddRadius = true
                    )
        }

        return barrier
    }
}