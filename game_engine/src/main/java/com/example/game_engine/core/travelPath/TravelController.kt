package com.example.game_engine.core.travelPath

import com.example.game_engine.objects.BaseObject
import com.example.game_engine.objects.Actor
import com.example.game_engine.objects.builders.Bridge
import com.example.game_engine.objects.builders.Castle
import com.example.game_engine.objects.builders.Tower
import com.example.game_engine.objects.persons.Archer
import com.example.game_engine.objects.persons.Tnt
import com.example.game_engine.objects.persons.Warrior
import com.example.game_engine.objects.support.Step
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TravelController @Inject constructor(
    private val pathExperimental: PathExperimental,
    private val travelTarget: TravelTarget,
    private val targetOnDefense: TargetOnDefense,
    private val move: Move,

) {
    private lateinit var fields: MutableList<Actor>
    private lateinit var targets: MutableList<Actor>
    private lateinit var enemies: MutableList<Actor>
    private var isStart = false
    private var isPause = false
    private lateinit var bridge: Bridge
    private lateinit var castle: Castle


    fun start(
        enemies: MutableList<Actor>,
        targets: MutableList<Actor>,
        fields: MutableList<Actor>,
        bridge: Bridge,
        castle: Castle,
    ) {
        this.enemies = enemies
        this.targets = targets
        this.fields = fields
        this.bridge = bridge
        this.castle = castle
        isStart = true
        isPause = false
    }

    fun removeBarrier(item: BaseObject) {
        fields.remove(item)
    }

    fun setPath(
        enemy: Actor,
        onNewPath: Boolean
    ) {
//        if (onNewPath) {
//            travelTarget.setCenterDestinationOnNewPath(enemy, targets)
//        }
        enemy.path.clear()
        enemy.barrierPastId.clear()
        enemy.isStuck = false
        enemy.onAvoidDest = false
        enemy.reachDest = false
        enemy.steps = 0
        pathExperimental.setPath(enemy, fields)
//            path.setPath(enemy, fields)
    }

    fun addPath(
        target: Actor,
        enemy: Actor,
        dest: Step,
        free: Boolean,
        notChangeTargetId: Boolean = false
    ) {
        enemy.barrierPastId.clear()
        enemy.isStuck = false
        enemy.onAvoidDest = false
        enemy.reachDest = false
        enemy.steps = 0
        pathExperimental.addPath(target, enemy, dest, free, notChangeTargetId,fields)
    }

    fun choseTarget(enemy: Actor) {
        when(enemy){
            is Tnt ->travelTarget.choseTargetTnt(enemy, targets)
            else->travelTarget.choseTarget(enemy, targets)
        }
    }

    fun seekTargetOnBattleField(enemy: Actor) {

    }

    fun choseDefenseTarget(defence: BaseObject, enemies: MutableList<Actor>) {
        when (defence) {
            is Tower -> {}
            is Warrior -> targetOnDefense.choseWarriorTarget(defence)
            is Archer -> targetOnDefense.choseTarget(defence, enemies)
        }
    }

    suspend fun goToTargetOnPath(
        enemy: Actor,
        onReachDestCallback: () -> Unit = {},
        oneStepCallback: () -> Unit = {}
    ) {
//       move.goToTargetOnPath(enemy)
        move.goToTargetOnPathExperimental(enemy, onReachDestCallback, oneStepCallback)
    }

    fun resetAllTargets() {
        targets.forEach {
            it.slotsCloseAttack.forEach { slot ->
                slot.itemIdList.clear()
            }
        }

        enemies.forEach {
            it.hasTarget = null
        }
    }
}

