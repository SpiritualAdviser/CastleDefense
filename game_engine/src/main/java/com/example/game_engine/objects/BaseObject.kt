package com.example.game_engine.objects

import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.MutableState
import androidx.compose.ui.unit.Dp
import com.example.game_engine.core.animation.Sprite
import com.example.game_engine.objects.support.CollisionPadding

import kotlinx.coroutines.Job

interface BaseObject {
    var id: String
    var x: Float
    var y: Float
    var width: Dp
    var height: Dp

    var canDrag: Boolean
    var usePadding: Boolean
    var collisionPadding: CollisionPadding
    var paddingTargetSlot: CollisionPadding
    var paddingZIndex: CollisionPadding

    var xGlobal: Float
    var yGlobal: Float
    var needTint: MutableState<Boolean>
    var onDestroy: Boolean

    var steps: Int

    var assetImage: MutableIntState
    var alpha: MutableFloatState
    var zIndex: MutableFloatState
    var angle: MutableFloatState
    var resist: Float
    var lifeProgress: MutableFloatState
    var showLifeIndicator: MutableState<Boolean>
    var speed: Int

    /**
     * animation sprite
     */
    var sprite: Sprite?
    var animationJob: Job?
    var movingJob: Job?
}