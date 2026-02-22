package com.example.game_engine.objects

import androidx.compose.runtime.MutableState
import com.example.game_engine.objects.support.Step
import com.example.game_engine.objects.support.DirectionToTarget
import com.example.game_engine.objects.support.RoundDirection


interface Battle {

    var powerOfHit: Int
    var speedAttack: Int
    var timeAttack: Float
    var hasTarget: String?
    val isTarget: MutableSet<String>
    var destination: Step
    var directionToTarget: DirectionToTarget
    var directionOnAvoid: RoundDirection
    var reachDest: Boolean
    var onAvoidDest: Boolean
    var isStuck: Boolean
    var wasCollide: Boolean
    var needMoveInfinity: Boolean
    val path: MutableList<Step>
    val pathOnFree: MutableList<Step>
    var barrierPastId: MutableSet<String>
    var defenseSlot: Actor?
    var numberActorsInDefenseSlot: Int
    var maxActorsInDefenseSlot: Int
    var defenseOverlay: MutableState<Actor?>

    val slotsCloseAttack: MutableList<Step>
    val slotsLongAttack: MutableList<Step>
}

