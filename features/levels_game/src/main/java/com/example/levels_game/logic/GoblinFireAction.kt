package com.example.levels_game.logic

import androidx.compose.runtime.snapshots.SnapshotStateList
import com.example.towerdefense.core.travelPath.TravelController
import com.example.towerdefense.helper.ObjectBuilder
import com.example.towerdefense.helper.ScreenSize
import com.example.towerdefense.objects.BaseObject
import com.example.towerdefense.objects.Battle
import com.example.towerdefense.objects.Actor
import com.example.towerdefense.objects.builders.Bridge
import com.example.towerdefense.objects.builders.Castle
import com.example.towerdefense.objects.builders.Tower
import com.example.towerdefense.objects.persons.Warrior
import com.example.towerdefense.objects.support.Field
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

class GoblinFireAction @Inject constructor(
    private val objectBuilder: ObjectBuilder,
    private val travelController: TravelController,
    private val animationLevel: AnimationLevel,
    private val towerAction: TowerAction,
    private val screenSize: ScreenSize
) {
    private val goblinFires = mutableListOf<Actor>()
    private var targets = mutableListOf<Actor>()
    private lateinit var bridge: Bridge
    private lateinit var castle: Castle
    private var battleAreaY = 0F

    fun start(defense: MutableList<Actor>, castle: Castle, bridge: Bridge) {
        targets = defense
        this.bridge = bridge
        this.castle = castle
    }

    fun createGoblinFire(
        number: Int,
        battleArea: Field,
        goblinsFireOnScene: SnapshotStateList<Actor>,
        enemies: MutableList<Actor>
    ) {
        val goblins = objectBuilder.createGoblinFire(number, battleArea)
        goblinsFireOnScene.addAll(goblins)
        enemies.addAll(goblins)
        goblinFires.addAll(goblins)
    }

    fun runLogic(viewModelScope: CoroutineScope, battleAreaY: Float) {
        this.battleAreaY = battleAreaY

        goblinFires.forEach { goblinFire ->
            if (goblinFire.hasTarget == null && !goblinFire.onDestroy) {

                travelController.choseTarget(goblinFire)
                runEnemyAnimation(goblinFire, viewModelScope)
                if (goblinFire.hasTarget != null) {
                    travelController.setPath(goblinFire, false)
                    move(goblinFire, viewModelScope)
                } else {
                    goToBridge(goblinFire, viewModelScope)
                }
            }
        }
    }

    private fun move(goblinFire: Actor, viewModelScope: CoroutineScope) {

        if (goblinFire.path.isNotEmpty()) {
//            runEnemyAnimation(goblinFire, viewModelScope)

            goblinFire.movingJob = viewModelScope.launch {
                travelController.goToTargetOnPath(
                    goblinFire,
                    oneStepCallback = { changeZIndex(goblinFire) })
                if (!goblinFire.onDestroy) {
                    onReachDest(goblinFire)
                }
            }
        }
    }

    private fun changeZIndex(goblinFire: Actor) {
        val offsetY = screenSize.dpToFloat(goblinFire.paddingZIndex.top)
        goblinFire.zIndex.floatValue =
            goblinFire.y + this.battleAreaY + offsetY
    }

    private suspend fun onReachDest(goblinFire: Actor) {
        val target = targets.find { it.id == goblinFire.hasTarget && !it.onDestroy }

        if (target != null) {
            onFight(goblinFire, target)
            when (target) {
                is Warrior -> target.isTarget.add(goblinFire.id)
            }
        } else {
            goblinFire.hasTarget = null
        }
    }

    private fun runEnemyAnimation(enemy: Actor, viewModelScope: CoroutineScope) {
        if (enemy.animationJob == null) {
            enemy.animationJob = viewModelScope.launch {
                animationLevel.animationMoving(enemy)
            }
        }
    }

    private suspend fun onFight(goblinFire: Actor, target: Actor) {
        if (!target.onDestroy) {
            animationLevel.fightEnemy(goblinFire, { hitLoop(goblinFire, target) })
        }
    }

    private fun hitLoop(
        goblinFire: Actor,
        defense: Actor,
    ) {
        if (goblinFire.lifeProgress.floatValue > 0 && defense.lifeProgress.floatValue > 0) {
            hit(goblinFire, defense)
        } else {
            stopFightAttacker(goblinFire)
            onEndFight(goblinFire, defense)
        }
    }

    private fun onEndFight(goblinFire: Actor, defense: Actor) {

        if (goblinFire.lifeProgress.floatValue <= 0 && !goblinFire.onDestroy) {
            onDestroy(goblinFire)
        }
        if (defense.lifeProgress.floatValue <= 0 && !defense.onDestroy) {
            onDestroy(defense)
            animationLevel.fightEnd(defense)
        }
    }

    private fun stopFightAttacker(goblinFire: BaseObject) {
        animationLevel.fightEnd(goblinFire)
        if (!goblinFire.onDestroy) {
            goblinSurvival(goblinFire)
        }
    }

    private fun goblinSurvival(goblin: BaseObject) {
        animationLevel.idle(goblin)
        if (goblin is Battle) {
            goblin.hasTarget = null
        }
    }

    private fun onDestroy(destroyed: Actor) {
        destroyed.onDestroy = true
        destroyed.zIndex.floatValue = 0F

        when (destroyed) {
            is Tower -> towerDestroy(destroyed)
            is Castle -> castleDestroy(destroyed)
            else -> onDead(destroyed)
        }
    }

    private fun onDead(destroyed: Actor) {
        destroyed.showLifeIndicator.value = false
        animationLevel.dead(destroyed)
    }

    private fun towerDestroy(item: Tower) {
        towerAction.towerDestroy(item)
    }

    private fun castleDestroy(item: Castle) {
        towerAction.castleDestroy(item)
    }

    @Synchronized
    private fun hit(goblinFire: Actor, defense: BaseObject) {
        val hit = goblinFire.powerOfHit / defense.resist
        defense.lifeProgress.value -= hit
    }

    private fun goToBridge(goblinFire: Actor, viewModelScope: CoroutineScope) {
        goblinFire.hasTarget = bridge.id
        bridge.slotsCloseAttack.firstOrNull()?.let { positionRightSlot ->
            travelController.addPath(bridge, goblinFire, positionRightSlot, false, true)
        }

        goblinFire.movingJob = viewModelScope.launch {
            travelController.goToTargetOnPath(
                goblinFire,
                oneStepCallback = { onStep(goblinFire, viewModelScope) })
            if (!goblinFire.onDestroy) {
                goInCastleArea(goblinFire, viewModelScope)
            }
        }
    }

    private fun onStep(goblinFire: Actor, viewModelScope: CoroutineScope) {
        changeZIndex(goblinFire)
        if (!goblinFire.onDestroy && goblinFire.hasTarget == bridge.id) {

            travelController.choseTarget(goblinFire)
            if (goblinFire.hasTarget != bridge.id) {
                goblinFire.movingJob?.cancel()
                travelController.setPath(goblinFire, true)
                goblinFire.movingJob?.invokeOnCompletion {
                    move(goblinFire, viewModelScope)
                }
            }
        }
    }

    private fun goInCastleArea(goblinFire: Actor, viewModelScope: CoroutineScope) {

        goblinFire.hasTarget = castle.id
        bridge.slotsCloseAttack.lastOrNull()?.let { positionLeftSlot ->
            travelController.addPath(bridge, goblinFire, positionLeftSlot, true, true)
        }

        castle.slotsCloseAttack.firstOrNull()?.let { positionCastle ->
            positionCastle.x += (-50..60).random()
            travelController.addPath(
                castle, goblinFire, positionCastle, true,
            )
        }

        viewModelScope.launch {
            travelController.goToTargetOnPath(goblinFire)
            onFight(goblinFire, castle)
        }
    }
}