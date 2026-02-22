package com.example.game_engine.core.collisions

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game_engine.helper.ScreenSize
import com.example.game_engine.objects.BaseObject
import javax.inject.Inject
import kotlin.math.pow
import kotlin.math.sqrt

class Collisions @Inject constructor(
    private val screenSize: ScreenSize,
) {
//    fun <E : BaseObject, T : BaseObject> checkCollision(
//        enemy: E,
//        target: T,
//        alternativeEnemyX: Float? = null,
//        alternativeEnemyY: Float? = null,
//        alternativeTargetX: Float? = null,
//        alternativeTargetY: Float? = null,
//        usePadding: Boolean = false,
//    ): Boolean {
//        val collision = if (usePadding) {
//            checkCollisionWithPadding(
//                enemy,
//                target,
//                alternativeEnemyX,
//                alternativeEnemyY,
//                alternativeTargetX,
//                alternativeTargetY
//            )
//        } else {
//            checkCollisionDefault(
//                enemy,
//                target,
//                alternativeEnemyX,
//                alternativeEnemyY,
//                alternativeTargetX,
//                alternativeTargetY
//            )
//        }
//        return collision
//    }

    fun <E : BaseObject, T : BaseObject> checkCollisionRound(
        enemy: E,
        target: T,
        alternativeEnemyX: Float? = null,
        alternativeEnemyY: Float? = null,
        alternativeTargetX: Float? = null,
        alternativeTargetY: Float? = null,
        useAddRadius: Boolean = false,
        increaseEnemyRadius: Dp = 0.dp,
        increaseTargetRadius: Dp = 0.dp
    ): Boolean {
        val enemyRadius = screenSize.dpToFloat(enemy.collisionPadding.radius)
        val targetRadius = screenSize.dpToFloat(target.collisionPadding.radius)

        val collision = if (useAddRadius) {
            checkCollisionRoundWithPadding(
                enemy, target, enemyRadius, targetRadius, alternativeEnemyX,
                alternativeEnemyY,
                alternativeTargetX,
                alternativeTargetY,
                increaseEnemyRadius,
                increaseTargetRadius
            )

        } else {
            checkCollisionRoundDefault(
                enemy, target, enemyRadius, targetRadius, alternativeEnemyX,
                alternativeEnemyY,
                alternativeTargetX,
                alternativeTargetY
            )
        }
        return collision
    }

    private fun <E : BaseObject, T : BaseObject> checkCollisionDefault(
        enemy: E,
        target: T,
        alternativeEnemyX: Float? = null,
        alternativeEnemyY: Float? = null,
        alternativeTargetX: Float? = null,
        alternativeTargetY: Float? = null,
    ): Boolean {
        val xCollision: Boolean
        val yCollision: Boolean

        val enemyWidthF: Float = enemy.width.value * screenSize.density
        val enemyHeightF: Float = enemy.height.value * screenSize.density

        val targetWidthF: Float = target.width.value * screenSize.density
        val targetHeightF: Float = target.height.value * screenSize.density

        var enemyX = enemy.x
        var enemyY = enemy.y
        var targetX = target.x
        var targetY = target.y

        alternativeEnemyX?.let {
            enemyX = it
        }
        alternativeEnemyY?.let {
            enemyY = it
        }
        alternativeTargetX?.let {
            targetX = it
        }
        alternativeTargetY?.let {
            targetY = it
        }

        xCollision = enemyX < targetX + targetWidthF && enemyX + enemyWidthF > targetX

        yCollision = enemyY < targetY + targetHeightF && enemyY + enemyHeightF > targetY

        if (xCollision) {
            println()
        }
        if (yCollision) {
            println()
        }
        if (yCollision && xCollision) {
            println()
        }

        return xCollision && yCollision
    }


    private fun <E : BaseObject, T : BaseObject> checkCollisionWithPadding(
        enemy: E,
        target: T,
        alternativeEnemyX: Float? = null,
        alternativeEnemyY: Float? = null,
        alternativeTargetX: Float? = null,
        alternativeTargetY: Float? = null,
    ): Boolean {
        val xCollision: Boolean
        val yCollision: Boolean

        val startEnemyPadding = screenSize.dpToFloat(enemy.collisionPadding.start)
        val topEnemyPadding = screenSize.dpToFloat(enemy.collisionPadding.top)
        val endEnemyPadding = screenSize.dpToFloat(enemy.collisionPadding.end)
        val downEnemyPadding = screenSize.dpToFloat(enemy.collisionPadding.down)

        val startTargetPadding = screenSize.dpToFloat(target.collisionPadding.start)
        val topTargetPadding = screenSize.dpToFloat(target.collisionPadding.top)
        val endTargetPadding = screenSize.dpToFloat(target.collisionPadding.end)
        val downTargetPadding = screenSize.dpToFloat(target.collisionPadding.down)

        val enemyWidthPadding = startEnemyPadding + endEnemyPadding
        val enemyHeightPadding = topEnemyPadding + downEnemyPadding

        val targetWidthPadding = startTargetPadding + endTargetPadding
        val targetHeightPadding = topTargetPadding + downTargetPadding

        val enemyWidthF: Float = screenSize.dpToFloat(enemy.width) - enemyWidthPadding
        val enemyHeightF: Float = screenSize.dpToFloat(enemy.height) - enemyHeightPadding

        val targetWidthF: Float = screenSize.dpToFloat(target.width) - targetWidthPadding
        val targetHeightF: Float = screenSize.dpToFloat(target.height) - targetHeightPadding

        var enemyX = enemy.x + startEnemyPadding
        var enemyY = enemy.y + topEnemyPadding
        var targetX = target.x + startTargetPadding
        var targetY = target.y + topTargetPadding

        alternativeEnemyX?.let {
            enemyX = it + startEnemyPadding
        }
        alternativeEnemyY?.let {
            enemyY = it + topEnemyPadding
        }
        alternativeTargetX?.let {
            targetX = it + startTargetPadding
        }
        alternativeTargetY?.let {
            targetY = it + topTargetPadding
        }

        xCollision = enemyX < targetX + targetWidthF && enemyX + enemyWidthF > targetX

        yCollision = enemyY < targetY + targetHeightF && enemyY + enemyHeightF > targetY

        if (xCollision) {
            println()
        }
        if (yCollision) {
            println()
        }
        if (yCollision && xCollision) {
            println()
        }

        return xCollision && yCollision
    }

    fun <E : BaseObject, T : BaseObject> checkIntoArea(
        enemy: E,
        target: T,
        alternativeEnemyX: Float? = null,
        alternativeEnemyY: Float? = null,
        alternativeTargetX: Float? = null,
        alternativeTargetY: Float? = null,
        usePadding: Boolean = false
    ): Boolean {
        val xCollision: Boolean
        val yCollision: Boolean

        var enemyWidthF: Float = enemy.width.value * screenSize.density
        var enemyHeightF: Float = enemy.height.value * screenSize.density

        val targetWidthF: Float = target.width.value * screenSize.density
        val targetHeightF: Float = target.height.value * screenSize.density

        var enemyX = enemy.x
        var enemyY = enemy.y
        var targetX = target.x
        var targetY = target.y

        alternativeEnemyX?.let {
            enemyX = it
        }
        alternativeEnemyY?.let {
            enemyY = it
        }
        alternativeTargetX?.let {
            targetX = it
        }
        alternativeTargetY?.let {
            targetY = it
        }

        if (usePadding) {
            val startEnemyPadding = screenSize.dpToFloat(enemy.collisionPadding.start)
            val topEnemyPadding = screenSize.dpToFloat(enemy.collisionPadding.top)
            val endEnemyPadding = screenSize.dpToFloat(enemy.collisionPadding.end)
            val downEnemyPadding = screenSize.dpToFloat(enemy.collisionPadding.down)

            val enemyWidthPadding = startEnemyPadding + endEnemyPadding
            val enemyHeightPadding = topEnemyPadding + downEnemyPadding

            enemyWidthF -= enemyWidthPadding
            enemyHeightF -= enemyHeightPadding

            enemyX += startEnemyPadding
            enemyY += topEnemyPadding
        }

        xCollision = enemyX + enemyWidthF < targetX + targetWidthF && enemyX > targetX

        yCollision = enemyY + enemyHeightF < targetY + targetHeightF && enemyY > targetY

        if (xCollision) {
            println()
        }
        if (yCollision) {
            println()
        }
        if (yCollision && xCollision) {
            println()
        }

        return xCollision && yCollision
    }


    private fun <E : BaseObject, T : BaseObject> checkCollisionRoundDefault(
        enemy: E,
        target: T,
        enemyRadius: Float,
        targetRadius: Float,
        alternativeEnemyX: Float? = null,
        alternativeEnemyY: Float? = null,
        alternativeTargetX: Float? = null,
        alternativeTargetY: Float? = null,

        ): Boolean {
        var enemyX = enemy.x
        var enemyY = enemy.y
        var targetX = target.x
        var targetY = target.y

        alternativeEnemyX?.let {
            enemyX = it
        }
        alternativeEnemyY?.let {
            enemyY = it
        }
        alternativeTargetX?.let {
            targetX = it
        }
        alternativeTargetY?.let {
            targetY = it
        }

        val centerEnemyX = enemyX + screenSize.dpToFloat(enemy.width / 2)
        val centerEnemyY = enemyY + screenSize.dpToFloat(enemy.height / 2)

        val centerTargetX = targetX + screenSize.dpToFloat(target.width / 2)
        val centerTargetY = targetY + screenSize.dpToFloat(target.height / 2)

        val distanceBetween = sqrt(
            ((centerEnemyX - centerTargetX).pow(2)) + ((centerEnemyY - centerTargetY).pow(
                2
            ))
        )
        return distanceBetween < (enemyRadius + targetRadius)
    }

    private fun <T : BaseObject> checkCollisionRoundWithPadding(
        enemy: BaseObject,
        target: T,
        enemyRadius: Float,
        targetRadius: Float,
        alternativeEnemyX: Float? = null,
        alternativeEnemyY: Float? = null,
        alternativeTargetX: Float? = null,
        alternativeTargetY: Float? = null,
        increaseEnemyRadius: Dp,
        increaseTargetRadius: Dp,
    ): Boolean {
        val startEnemyPadding = screenSize.dpToFloat(enemy.collisionPadding.start)
        val topEnemyPadding = screenSize.dpToFloat(enemy.collisionPadding.top)

        val startTargetPadding = screenSize.dpToFloat(target.collisionPadding.start)
        val topTargetPadding = screenSize.dpToFloat(target.collisionPadding.top)

        var enemyX = enemy.x + startEnemyPadding
        var enemyY = enemy.y + topEnemyPadding

        var targetX = target.x + startTargetPadding
        var targetY = target.y + topTargetPadding

        alternativeEnemyX?.let {
            enemyX = it + startEnemyPadding
        }
        alternativeEnemyY?.let {
            enemyY = it + topEnemyPadding
        }
        alternativeTargetX?.let {
            targetX = it + startTargetPadding
        }
        alternativeTargetY?.let {
            targetY = it + topTargetPadding
        }

        val centerEnemyX = enemyX + enemyRadius
        val centerEnemyY = enemyY + enemyRadius

        val centerTargetX = targetX + targetRadius
        val centerTargetY = targetY + targetRadius

        val distanceBetween = sqrt(
            ((centerEnemyX - centerTargetX).pow(2)) + ((centerEnemyY - centerTargetY).pow(
                2
            ))
        )

        val currentEnemyRadius = enemyRadius + screenSize.dpToFloat(increaseEnemyRadius)
        val currentTargetRadius = targetRadius + screenSize.dpToFloat(increaseTargetRadius)

        return distanceBetween < (currentEnemyRadius + currentTargetRadius)
    }
}