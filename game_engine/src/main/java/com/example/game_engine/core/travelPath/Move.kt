package com.example.game_engine.core.travelPath

import com.example.core.gameConfig.GameConfig
import com.example.game_engine.core.state.State
import com.example.game_engine.objects.Actor
import com.example.game_engine.objects.support.Position
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.coroutines.EmptyCoroutineContext

class Move @Inject constructor(
    private val state: State

) {
    suspend fun goToTargetOnPath(enemy: Actor) {
        val offsetEnemyX = enemy.x
        val offsetEnemyY = enemy.y
        enemy.path.forEach { step ->
            withContext(EmptyCoroutineContext) {
//                enemy.xUi = step.x - offsetEnemyX
//                enemy.yUi = step.y - offsetEnemyY
                delay(GameConfig.TIME_DO_STEP_ENEMY)
            }
        }
    }

    suspend fun goToTargetOnPathExperimental(
        enemy: Actor,
        onReachDestCallback: () -> Unit,
        oneStepCallback: () -> Unit
    ) {
        move(enemy, onReachDestCallback, oneStepCallback)
        while (enemy.needMoveInfinity) {
            keepActiveCoroutine()
            if (enemy.path.size > 5) {
                move(enemy, onReachDestCallback, oneStepCallback)
            }
        }
    }

    private suspend fun move(
        enemy: Actor,
        onReachDestCallback: () -> Unit,
        oneStepCallback: () -> Unit
    ) {
        val iterator = enemy.path.iterator()
        var direction = Position.NONE
        while (enemy.path.size > 0 && !enemy.onDestroy) {
            enemy.path.firstOrNull()?.let { isStep ->
                enemy.x = isStep.x
                enemy.y = isStep.y

                if (direction != isStep.directionMoving && !enemy.onDestroy) {
                    state.emitDirectionMoving(isStep.directionMoving, enemy.id)
                    direction = isStep.directionMoving
                }

                synchronized(enemy.path) {
                    if (iterator.hasNext()) {
                        enemy.path.removeFirstOrNull()
                        oneStepCallback()
                    } else {
                        onReachDestCallback()
                    }
                }
                delay(enemy.speed.toLong())
            }
        }
//        state.emitDirectionMoving(Position.NONE, enemy.id)
    }

    private suspend fun keepActiveCoroutine() {
        delay(200)
//        Log.i("my", "keepActiveCoroutine")
    }
}