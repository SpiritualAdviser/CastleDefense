package com.example.game_engine.objects.support

import com.example.game_engine.objects.BaseObject

data class VectorMove(
    var vectorLength: Float = 20F,
    var currentEnemyStep: Step,
    var angleToTarget: Corner,
    var dest: Step,
    var isBarrier: BaseObject?,
) {
    val freeDirection: Boolean
        get() : Boolean {
            return isBarrier == null
        }
}