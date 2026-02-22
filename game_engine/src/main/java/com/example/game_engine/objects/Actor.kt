package com.example.game_engine.objects

import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.example.game_engine.objects.support.Step
import com.example.game_engine.core.animation.Sprite
import com.example.game_engine.objects.support.CollisionPadding
import com.example.game_engine.objects.support.DirectionToTarget
import com.example.game_engine.objects.support.RoundDirection
import kotlinx.coroutines.Job
import java.util.UUID

open class Actor(
    override var id: String = UUID.randomUUID().toString()
) : BaseObject, Battle {
    override var canDrag: Boolean = true
    override var x by mutableFloatStateOf(0f)
    override var y by mutableFloatStateOf(0f)
    override var xGlobal: Float = 0F
    override var yGlobal: Float = 0F

    override var usePadding: Boolean = true
    override var collisionPadding: CollisionPadding = CollisionPadding()
    override var paddingTargetSlot: CollisionPadding = CollisionPadding()
    override var paddingZIndex: CollisionPadding = CollisionPadding()

    override var needTint = mutableStateOf(false)
    override val slotsCloseAttack = mutableListOf<Step>()
    override val slotsLongAttack = mutableListOf<Step>()

    override var width = 50.dp
    override var height = 50.dp

    override var assetImage: MutableIntState = mutableIntStateOf(0)
    override var speed: Int = 1
    override var angle: MutableFloatState = mutableFloatStateOf(0f)
    override var alpha: MutableFloatState = mutableFloatStateOf(1f)
    override var zIndex: MutableFloatState = mutableFloatStateOf(0f)
    override var resist: Float = 1F
    override var lifeProgress: MutableFloatState = mutableFloatStateOf(1f)
    override var showLifeIndicator = mutableStateOf(true)

    override var sprite: Sprite? = null
    override var animationJob: Job? = null
    override var movingJob: Job? = null

    override var hasTarget: String? = null
    override var isTarget: MutableSet<String> = mutableSetOf()
    override var destination: Step = Step(0f, 0f)
    override var directionToTarget: DirectionToTarget = DirectionToTarget.STOP
    override var directionOnAvoid: RoundDirection = RoundDirection.STOP
    override var reachDest: Boolean = false
    override var onAvoidDest: Boolean = false
    override var isStuck: Boolean = false
    override var wasCollide: Boolean = false
    override var needMoveInfinity: Boolean = false
    override var path = mutableListOf<Step>()
    override var pathOnFree = mutableListOf<Step>()
    override var steps = 0
    override var powerOfHit: Int = 1
    override var speedAttack: Int = 100
    override var timeAttack: Float = 1F
    override var onDestroy: Boolean = false
    override var barrierPastId: MutableSet<String> = mutableSetOf()

    override var defenseSlot: Actor? = null
    override var numberActorsInDefenseSlot: Int = 0
    override var maxActorsInDefenseSlot: Int = 0
    override var defenseOverlay: MutableState<Actor?> = mutableStateOf(null)
}