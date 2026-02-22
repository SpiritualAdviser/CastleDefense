package com.example.game_engine.core.travelPath

import androidx.compose.ui.unit.dp
import com.example.core.gameConfig.GameConfig
import com.example.game_engine.helper.ScreenSize
import com.example.game_engine.objects.Actor
import com.example.game_engine.objects.builders.Bridge
import com.example.game_engine.objects.builders.Castle
import com.example.game_engine.objects.support.Position
import com.example.game_engine.objects.support.Step
import javax.inject.Inject
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sqrt

class TravelTarget @Inject constructor(
    private val screenSize: ScreenSize,
) {
    fun addTarget(target: Actor, enemy: Actor, dest: Step, notChangeTargetId: Boolean) {
        onCloseTarget(target, enemy, dest, notChangeTargetId)
    }

    fun choseTargetTnt(
        enemy: Actor,
        targets: MutableList<Actor>,
    ) {
        var distanceBetween = GameConfig.INIT_DISTANCE_BETWEEN
        var currentDistanceBetween = 0F
        var isTarget: Actor? = null
        var isPointTarget: Step? = null

        targets.forEach { target ->
            if (!target.onDestroy) {

                target.slotsLongAttack.forEachIndexed { index, pointTarget ->

                    currentDistanceBetween = sqrt(
                        ((enemy.x - pointTarget.x).pow(2)) + ((enemy.y - pointTarget.y).pow(
                            2
                        ))
                    )

                    if (abs(currentDistanceBetween) < abs(distanceBetween) && pointTarget.itemIdList.size < GameConfig.MAX_ENEMY_ON_TARGET) {
                        distanceBetween = currentDistanceBetween
                        isTarget = target
                        isPointTarget = pointTarget
                    }
                }
            }
        }

        if (isTarget != null) {
            onLongTarget(isTarget!!, enemy, isPointTarget)
        }
    }

    fun choseTarget(
        enemy: Actor,
        targets: MutableList<Actor>,
    ) {
        var distanceBetween = GameConfig.INIT_DISTANCE_BETWEEN
        var currentDistanceBetween = 0F
        var isTarget: Actor? = null
        var isPointTarget: Step? = null

        targets.forEach { target ->
            if (!target.onDestroy) {

                target.slotsCloseAttack.forEachIndexed { index, pointTarget ->

                    currentDistanceBetween = sqrt(
                        ((enemy.x - pointTarget.x).pow(2)) + ((enemy.y - pointTarget.y).pow(
                            2
                        ))
                    )

                    if (abs(currentDistanceBetween) < abs(distanceBetween) && pointTarget.itemIdList.size < GameConfig.MAX_ENEMY_ON_TARGET) {
                        distanceBetween = currentDistanceBetween
                        isTarget = target
                        isPointTarget = pointTarget
                    }
                }
            }
        }

        if (isTarget != null) {
            onCloseTarget(isTarget!!, enemy, isPointTarget)
        }
    }

    private fun onCloseTarget(
        target: Actor, enemy: Actor, pointTarget: Step?, notChangeTargetId: Boolean = false
    ) {
        pointTarget?.let { slot ->

            if (!notChangeTargetId) {
                slot.itemIdList.add(enemy.id)
                enemy.hasTarget = target.id
            }

            when (target) {
                is Bridge -> setCenterDestination(enemy, target, slot, true)
                is Castle -> setCenterDestination(enemy, target, slot, true)
                else -> setCenterDestination(enemy, target, slot)
            }
        }
    }

    private fun onLongTarget(
        target: Actor, enemy: Actor, pointTarget: Step?, notChangeTargetId: Boolean = false
    ) {
        pointTarget?.let { slot ->

            if (!notChangeTargetId) {
                slot.itemIdList.add(enemy.id)
                enemy.hasTarget = target.id
            }

            when (target) {
                is Bridge -> setCenterDestination(enemy, target, slot, true)
                is Castle -> setCenterDestination(enemy, target, slot, true)
                else -> setDestinationOnLongAttack(enemy, target, slot)
            }
        }
    }

    private fun setDestinationOnLongAttack(
        enemy: Actor,
        target: Actor,
        pointTarget: Step,
        onBridge: Boolean = false,
    ) {
        var destX = 0f
        var destY = 0f

        val paddingStart = screenSize.dpToFloat(enemy.collisionPadding.start)
        val paddingTop = screenSize.dpToFloat(enemy.collisionPadding.top)

        when (pointTarget.slotPosition) {
            Position.LEFT -> {
                destX = pointTarget.x - screenSize.dpToFloat(enemy.width ) + paddingStart
                destY = pointTarget.y - screenSize.dpToFloat(enemy.height / 2)
            }
            Position.RIGHT -> {
                destX = pointTarget.x - paddingStart
                destY = pointTarget.y - screenSize.dpToFloat(enemy.height / 2)
            }
            Position.UP -> {}
            Position.DOWN -> {}
            Position.NONE -> {}
        }
        enemy.destination.x = destX
        enemy.destination.y = destY
        enemy.destination.slotPosition = pointTarget.slotPosition
    }

    private fun setCenterDestination(
        enemy: Actor,
        target: Actor,
        pointTarget: Step,
        onBridge: Boolean = false,
    ) {
        var destX = 0f
        var destY = 0f

        val paddingStart = screenSize.dpToFloat(enemy.collisionPadding.start)
        val paddingTop = screenSize.dpToFloat(enemy.collisionPadding.top)

        if (onBridge) {
            println()
        }

        val offsetX = if (onBridge) {
            -enemy.width / 2
        } else {
            3.dp
        }

        val offsetY = if (onBridge) {
            screenSize.dpToFloat((enemy.height - enemy.collisionPadding.top) / 2)
        } else {
            0f
        }

        when (pointTarget.slotPosition) {
            Position.NONE -> {

                val targetCenterX = pointTarget.x + screenSize.dpToFloat(target.width / 2)
                val targetCenterY = pointTarget.y + screenSize.dpToFloat(target.height / 2)

                destX = targetCenterX - screenSize.dpToFloat(enemy.width)
                destY = targetCenterY - screenSize.dpToFloat(enemy.height / 2)
            }

            Position.LEFT -> {
                destX = pointTarget.x - screenSize.dpToFloat(enemy.width + offsetX) + paddingStart
                destY = pointTarget.y - screenSize.dpToFloat(enemy.height / 2)
            }

            Position.UP -> {}
            Position.RIGHT -> {
                destX = pointTarget.x - paddingStart
                destY = pointTarget.y - screenSize.dpToFloat(enemy.height / 2)
            }

            Position.DOWN -> {
                destX = pointTarget.x - screenSize.dpToFloat(enemy.width / 2)
                destY = pointTarget.y - paddingTop
            }
        }
        enemy.destination.x = destX
        enemy.destination.y = destY - offsetY
        enemy.destination.slotPosition = pointTarget.slotPosition
    }
}