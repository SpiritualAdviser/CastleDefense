package com.example.game_engine.core.state

import com.example.game_engine.objects.BaseObject
import com.example.game_engine.objects.Actor
import com.example.game_engine.objects.support.Position
import kotlinx.coroutines.flow.MutableSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class State @Inject constructor() {
    var onReachDestFlow = MutableSharedFlow<Actor>()
    var directionMoving = MutableSharedFlow<Pair<Position, String>>()
    var onDead = MutableSharedFlow<Actor>()
    var onDeadAddScore = MutableSharedFlow<Actor>()
    var onDestroy = MutableSharedFlow<Actor>()
    var onEndFight = MutableSharedFlow<Pair<BaseObject, BaseObject>>()

    suspend fun emitReachDest(enemy: Actor) {
        onReachDestFlow.emit(enemy)
    }

    suspend fun emitOnDead(item: Actor) {
        onDead.emit(item)
    }

    suspend fun emitOnDeadAddScore(item: Actor) {
        onDeadAddScore.emit(item)
    }

    suspend fun emitOnDestroy(item: Actor) {
        onDestroy.emit(item)
    }

    suspend fun emitOnEndFight(itemDestroy: BaseObject, itemSurvival: BaseObject) {
        onEndFight.emit(itemDestroy to itemSurvival)
    }

    suspend fun emitDirectionMoving(position: Position, enemyId: String) {
        directionMoving.emit(position to enemyId)
    }

}