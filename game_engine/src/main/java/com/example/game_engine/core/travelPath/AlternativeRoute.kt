package com.example.game_engine.core.travelPath

import com.example.game_engine.helper.ScreenSize
import com.example.game_engine.objects.BaseObject
import com.example.game_engine.objects.Actor
import com.example.game_engine.objects.support.CenterWithPadding
import com.example.game_engine.objects.support.Corner
import com.example.game_engine.objects.support.RoundDirection
import com.example.game_engine.objects.support.Step
import javax.inject.Inject
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

class AlternativeRoute @Inject constructor(
    private val directionHelper: DirectionHelper,
    private val screenSize: ScreenSize,
) {

    fun findBypassDestExperimental(
        enemy: Actor, barrier: BaseObject, roundDirection: RoundDirection? = null,
    ): Step {
        return experimental(enemy, barrier, roundDirection)
    }

    private fun experimental(
        enemy: Actor,
        barrier: BaseObject,
        roundDirection: RoundDirection? = null,
    ): Step {
        val enemyCorner = getCorner(enemy, barrier, false)
        val targetCorner = getCorner(enemy, barrier, true)

        enemy.directionOnAvoid = getPrimaryDirectionToAvoid(enemyCorner, targetCorner)

        var directionOnClock = enemy.directionOnAvoid

        roundDirection?.let {
            directionOnClock = it
            enemy.directionOnAvoid = it
        }

        val nextStep = getNextStep(enemy, directionOnClock, barrier, enemyCorner)

        return nextStep
    }

    private fun getNextStep(
        enemy: Actor,
        direction: RoundDirection,
        barrier: BaseObject,
        enemyCorner: Corner,
    ): Step {

        val barrierPadding = getCenterWithPadding(barrier, Step(barrier.x, barrier.y))
        val radiusWithBarrier = enemyCorner.radius
//        1° = π/180 радиан ≈ 0.0174 рад

        val nextDegrees = when (direction) {
            RoundDirection.COUNTER_CLOCK -> enemyCorner.cornerDegrees - 10F
            RoundDirection.CLOCK -> enemyCorner.cornerDegrees + 10F
            RoundDirection.STOP -> enemyCorner.cornerDegrees
        }

        var x =
            barrierPadding.centerX + (radiusWithBarrier * cos(Math.toRadians(nextDegrees)).toFloat())
        var y =
            barrierPadding.centerY + (radiusWithBarrier * sin(Math.toRadians(nextDegrees)).toFloat())

        x -= (screenSize.dpToFloat(enemy.collisionPadding.radius) + screenSize.dpToFloat(enemy.collisionPadding.start))
        y -= (screenSize.dpToFloat(enemy.collisionPadding.radius) + screenSize.dpToFloat(enemy.collisionPadding.top))

        return Step(x = x, y = y)
    }

    private fun getPrimaryDirectionToAvoid(
        enemyCorner: Corner, targetCorner: Corner
    ): RoundDirection {
        var startAngleEnemy = 0F
        var endAngleEnemy = 0F

        if (enemyCorner.cornerDegrees < 0) {
            startAngleEnemy = abs(enemyCorner.cornerDegrees).toFloat()
            endAngleEnemy = startAngleEnemy + 180
        } else {
            startAngleEnemy = 360 - abs(enemyCorner.cornerDegrees).toFloat()
            endAngleEnemy = startAngleEnemy - 180
        }
        val currentAngleTarget = if (targetCorner.cornerDegrees < 0) {
            abs(targetCorner.cornerDegrees).toFloat()
        } else {
            360 - abs(targetCorner.cornerDegrees).toFloat()
        }

        return if (startAngleEnemy > endAngleEnemy) {
            when (currentAngleTarget) {
                in endAngleEnemy..startAngleEnemy -> RoundDirection.CLOCK
                else -> RoundDirection.COUNTER_CLOCK
            }
        } else {
            when (currentAngleTarget) {
                in startAngleEnemy..endAngleEnemy -> RoundDirection.COUNTER_CLOCK
                else -> RoundDirection.CLOCK
            }
        }
    }

    private fun getCorner(
        enemy: Actor, barrier: BaseObject, onDestTarget: Boolean = false
    ): Corner {
        val barrierPadding = getCenterWithPadding(barrier, Step(barrier.x, barrier.y))
        val stepEnemy = directionHelper.getActualStep(enemy)

        val enemyPadding = getCenterWithPadding(enemy, Step(stepEnemy.x, stepEnemy.y))

        var enemyCenterX = enemyPadding.centerX
        var enemyCenterY = enemyPadding.centerY

        if (onDestTarget) {
            enemyCenterX = enemy.destination.x
            enemyCenterY = enemy.destination.y
        }
        val radius = getRadius(enemy, barrierPadding, enemyPadding, onDestTarget)

        val angle =
            atan2(enemyCenterY - barrierPadding.centerY, enemyCenterX - barrierPadding.centerX)
        val cosCorner = (enemyCenterX - barrierPadding.centerX) / radius
        val sinCorner = (enemyCenterY - barrierPadding.centerY) / radius

        return Corner(cosCorner, sinCorner, angle, radius)
    }


    private fun getRadius(
        enemy: Actor,
        barrierPadding: CenterWithPadding,
        enemyPadding: CenterWithPadding,
        onDestTarget: Boolean
    ): Float {
        var radius = sqrt(
            ((barrierPadding.centerX - enemyPadding.centerX).pow(2)) + ((barrierPadding.centerY - enemyPadding.centerY).pow(
                2
            ))
        )

        if (!onDestTarget) {
            if (enemy.collisionPadding.radiusWithBarrier == 0F) {
                enemy.collisionPadding.radiusWithBarrier = radius
            } else {
                radius = enemy.collisionPadding.radiusWithBarrier
            }
        }
        return radius
    }

    private fun getCenterWithPadding(
        item: BaseObject, actualEnemyStep: Step
    ): CenterWithPadding {

        val x = actualEnemyStep.x + screenSize.dpToFloat(item.collisionPadding.start)
        val y = actualEnemyStep.y + screenSize.dpToFloat(item.collisionPadding.top)

        val centerX = x + screenSize.dpToFloat(item.collisionPadding.radius)
        val centerY = y + screenSize.dpToFloat(item.collisionPadding.radius)
        return CenterWithPadding(x = x, y = y, centerX = centerX, centerY = centerY)
    }
}