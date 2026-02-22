package com.example.game_engine.core.travelPath

import com.example.game_engine.core.collisions.Collisions
import com.example.game_engine.objects.BaseObject
import com.example.game_engine.objects.Actor
import com.example.game_engine.objects.support.RoundDirection

import javax.inject.Inject

class Path @Inject constructor(
    private val alternativeRoute: AlternativeRoute,
    private val directionHelper: DirectionHelper,
    private val collisions: Collisions,
    private val stepper: Stepper
) {

    fun setPath(
        enemy: Actor,
        fields: MutableList<BaseObject>,
    ) {
        directionHelper.setDirectionToTarget(enemy)
        madeFreePath(enemy, fields)
    }

    private fun madeFreePath(
        enemy: Actor,
        fields: MutableList<BaseObject>,
    ) {
        enemy.barrierPastId.clear()
        var onFree = true

        while (!enemy.reachDest && !enemy.isStuck && onFree) {
            stepper.setNextStep(enemy)

            checkBarrier(enemy, fields)?.let { isBarrier ->
                onFree = false
                enemy.path.removeLastOrNull()
                enemy.onAvoidDest = true
                goToAvoidDest(enemy, isBarrier, fields)
            }
        }
    }

    private fun goToAvoidDest(
        enemy: Actor,
        barrier: BaseObject,
        fields: MutableList<BaseObject>,
        directionOnAvoid: RoundDirection? = null,
    ) {
        val avoidStep =
            alternativeRoute.findBypassDestExperimental(enemy, barrier, directionOnAvoid)

        while (!enemy.isStuck && !enemy.reachDest && enemy.onAvoidDest) {
            stepper.setNextStep(enemy, avoidStep)
            loopGoToAvoidDest(enemy, fields,barrier)
        }
    }

    private fun loopGoToAvoidDest(enemy: Actor, fields: MutableList<BaseObject>, barrier: BaseObject) {
        if (!enemy.isStuck && !enemy.reachDest) {
            val isBarrier = canGoFree(enemy, fields)

            if (isBarrier != null) {
                enemy.onAvoidDest = true
                enemy.path
                goToAvoidDest(enemy, isBarrier, fields, enemy.directionOnAvoid)
            } else {
                println()
                madeFreePath(enemy, fields)
            }
        }
    }

    private fun canGoFree(
        enemy: Actor,
        fields: MutableList<BaseObject>
    ): BaseObject? {
        var barrier: BaseObject? = null
        var lengthStep = 10
        var timesStep = 0
        var collide = false

        var actualStep = directionHelper.getActualStep(enemy)
        directionHelper.setDirectionToTarget(enemy, actualStep)

        while (lengthStep >= 0 && !collide) {
            --lengthStep
            ++timesStep
            stepper.setNextStep(enemy)
            checkBarrier(enemy, fields)?.let {
                barrier = it
                collide = true
            }
        }

        stepBack(enemy, timesStep)

        actualStep = directionHelper.getActualStep(enemy)
        directionHelper.setDirectionToTarget(enemy, actualStep)

        return barrier
    }

    private fun stepBack(enemy: Actor, counter: Int) {
        repeat(counter) {
            enemy.path.removeLastOrNull()
        }
    }

    private fun checkBarrier(enemy: Actor, fields: MutableList<BaseObject>): BaseObject? {
        val actualStep = directionHelper.getActualStep(enemy)
        val barrier: BaseObject? = fields.find {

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