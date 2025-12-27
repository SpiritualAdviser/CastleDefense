package com.example.game_engine.objects.support

import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.example.game_engine.core.animation.Sprite
import com.example.game_engine.objects.BaseObject
import kotlinx.coroutines.Job
import java.util.UUID

class Field(override var id: String = UUID.randomUUID().toString()) : BaseObject {
    override var canDrag = true

    override var x by mutableFloatStateOf(200f)
    override var y by mutableFloatStateOf(180f)
    override var xGlobal: Float = 0F
    override var yGlobal: Float = 0F

    override var usePadding: Boolean = true
    override var collisionPadding: CollisionPadding = CollisionPadding()
    override var paddingTargetSlot: CollisionPadding = CollisionPadding()
    override var paddingZIndex: CollisionPadding = CollisionPadding()
    override var speed: Int = 1
    override var needTint = mutableStateOf(false)

    override var width = 50.dp
    override var height = 50.dp
    override var steps = 0
    override var onDestroy: Boolean = false

    override var assetImage: MutableIntState = mutableIntStateOf(0)

    override var angle: MutableFloatState = mutableFloatStateOf(0f)
    override var alpha: MutableFloatState = mutableFloatStateOf(1f)
    override var zIndex: MutableFloatState = mutableFloatStateOf(0f)
    override var resist: Float = 1F
    override var lifeProgress: MutableFloatState = mutableFloatStateOf(1f)
    override var showLifeIndicator = mutableStateOf(false)
    override var sprite: Sprite? = null
    override var animationJob: Job? = null
    override var movingJob: Job? = null
}