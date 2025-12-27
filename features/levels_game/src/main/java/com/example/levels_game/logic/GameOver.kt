package com.example.levels_game.logic

import androidx.compose.runtime.snapshots.SnapshotStateList
import com.example.towerdefense.objects.Actor
import javax.inject.Inject

class GameOver @Inject constructor() {
    @Synchronized
    fun gameLogicStop(
        vararg arrays: MutableList<Actor>,
    ) {
        arrays.forEach { array ->
            array.forEach {
                it.onDestroy = true
                it.path.clear()
                it.sprite?.stopAnimation()
                it.sprite?.job?.cancel()
                it.animationJob?.cancel()
                it.movingJob?.cancel()
            }
            array.clear()
        }
    }

    @Synchronized
    fun composeStop(
        vararg snapshots: SnapshotStateList<Actor>
    ) {
        snapshots.forEach { snapshot ->
            snapshot.forEach {
                it.onDestroy = true
                it.path.clear()
                it.sprite?.stopAnimation()
                it.sprite?.job?.cancel()
                it.animationJob?.cancel()
                it.movingJob?.cancel()
            }
        }
    }

    fun stopActor(actor: Actor) {
        actor.path.clear()
        actor.sprite?.stopAnimation()
        actor.sprite?.job?.cancel()
        actor.animationJob?.cancel()
        actor.movingJob?.cancel()
    }

}