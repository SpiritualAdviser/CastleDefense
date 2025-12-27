package com.example.levels_game.logic

import androidx.compose.runtime.snapshots.SnapshotStateList
import com.example.towerdefense.core.collisions.Collisions
import com.example.towerdefense.core.travelPath.DirectionHelper
import com.example.towerdefense.core.travelPath.TravelController
import com.example.towerdefense.helper.ObjectBuilder
import com.example.towerdefense.helper.ScreenSize
import com.example.towerdefense.objects.Actor
import com.example.towerdefense.objects.BaseObject
import com.example.towerdefense.objects.Battle
import com.example.towerdefense.objects.builders.Bridge
import com.example.towerdefense.objects.builders.Castle
import com.example.towerdefense.objects.builders.Tower
import com.example.towerdefense.objects.bulets.TntExplosion
import com.example.towerdefense.objects.persons.Archer
import com.example.towerdefense.objects.persons.GoblinFire
import com.example.towerdefense.objects.persons.Warrior
import com.example.towerdefense.objects.support.Field
import com.example.towerdefense.objects.support.ShootDirection
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject


class TntAction @Inject constructor(
    private val objectBuilder: ObjectBuilder,
    private val travelController: TravelController,
    private val animationLevel: AnimationLevel,
    private val towerAction: TowerAction,
    private val directionHelper: DirectionHelper,
    private val screenSize: ScreenSize,
    private val collisions: Collisions,
) {
    private val goblinsTnt = mutableListOf<Actor>()
    private var targets = mutableListOf<Actor>()
    private lateinit var bullets: SnapshotStateList<Actor>
    private lateinit var bridge: Bridge
    private lateinit var castle: Castle
    private var battleAreaY = 0F

    fun start(
        defense: MutableList<Actor>,
        castle: Castle,
        bridge: Bridge,
        bullets: SnapshotStateList<Actor>
    ) {
        targets = defense
        this.bridge = bridge
        this.castle = castle
        this.bullets = bullets
    }

    fun createGoblinTnt(
        number: Int,
        battleArea: Field,
        goblinsTntOnScene: SnapshotStateList<Actor>,
        enemies: MutableList<Actor>
    ) {
        val goblins = objectBuilder.createGoblinTnt(number, battleArea)
        enemies.addAll(goblins)
        goblinsTntOnScene.addAll(goblins)
        goblinsTnt.addAll(goblins)
    }

    fun runLogic(viewModelScope: CoroutineScope, battleAreaY: Float) {
        this.battleAreaY = battleAreaY

        goblinsTnt.forEach { goblinsTnt ->
            if (goblinsTnt.hasTarget == null && !goblinsTnt.onDestroy) {

                travelController.choseTarget(goblinsTnt)
                runEnemyAnimation(goblinsTnt, viewModelScope)

                if (goblinsTnt.hasTarget != null) {
                    travelController.setPath(goblinsTnt, false)
                    move(goblinsTnt, viewModelScope)
                } else {
                    goToBridge(goblinsTnt, viewModelScope)
                }
            }
        }
    }

    private fun move(goblinsTnt: Actor, viewModelScope: CoroutineScope) {

        if (goblinsTnt.path.isNotEmpty()) {

            goblinsTnt.movingJob = viewModelScope.launch {
                travelController.goToTargetOnPath(
                    goblinsTnt,
                    oneStepCallback = { changeZIndex(goblinsTnt) })
                if (!goblinsTnt.onDestroy) {
                    onReachDest(goblinsTnt)
                }
            }
        }
    }

    private fun changeZIndex(goblinsTnt: Actor) {
        checkReachPointAttack(goblinsTnt)

        val offsetY = screenSize.dpToFloat(goblinsTnt.paddingZIndex.top)
        goblinsTnt.zIndex.floatValue =
            goblinsTnt.y + this.battleAreaY + offsetY
    }

    private fun checkReachPointAttack(goblinsTnt: Actor) {
        if (goblinsTnt.hasTarget != bridge.id && goblinsTnt.hasTarget != castle.id) {
            val shootDirection = getVectorToTarget(goblinsTnt)

            if (shootDirection.lengthToTarget < 350) {
                goblinsTnt.path.clear()
                animationLevel.idleTnt(goblinsTnt, true)
            }
        }
    }

    private fun getVectorToTarget(goblinTnt: Actor): ShootDirection {
        val targetPosition = goblinTnt.destination

        val direction = directionHelper.getShootDirection(goblinTnt, targetPosition)
        return direction
    }

    private suspend fun onReachDest(goblinsTnt: Actor) {
        onFight(goblinsTnt)
    }

    private fun runEnemyAnimation(enemy: Actor, viewModelScope: CoroutineScope) {
        if (enemy.animationJob == null) {
            enemy.animationJob = viewModelScope.launch {
                animationLevel.animationMoving(enemy)
            }
        }
    }

    private suspend fun onFight(goblinsTnt: Actor) {
        var target = targets.find { it.id == goblinsTnt.hasTarget && !it.onDestroy }

        if (goblinsTnt.hasTarget == castle.id) {
            target = castle
            goblinsTnt.destination = castle.slotsLongAttack.first()
        }

        if (target != null) {
            longRangeAttack(goblinsTnt, target)
        } else {
            goblinsTnt.hasTarget = null
        }
    }

    private suspend fun longRangeAttack(goblinsTnt: Actor, target: Actor) {

        delay(2000)
        if (!target.onDestroy && !goblinsTnt.onDestroy) {
            val vectorAttack = getVectorToTarget(goblinsTnt)

            animationLevel.fightTntEnemy(goblinsTnt, vectorAttack) {
                onShot(goblinsTnt, target, vectorAttack)
            }
        } else {
            hitLoop(goblinsTnt, target)
        }
    }

    private fun onShot(goblinsTnt: Actor, target: Actor, vectorAttack: ShootDirection?) {
        if (target.onDestroy) {
            animationLevel.fightEnd(goblinsTnt)
            hitLoop(goblinsTnt, target)
            return
        }

        vectorAttack?.let {
            var offsetX = 0F
            var offsetY = 0F

            val tntExplosion = getTntExplosive(goblinsTnt)
            when (target) {
                is GoblinFire -> {
                    offsetX = (-40..40).random().toFloat()
                    offsetY = (-20..20).random().toFloat()
                }

                is Tower -> {
                    offsetX = (-100..80).random().toFloat()
                    offsetY = (-100..80).random().toFloat()
                }

                is Warrior -> {
                    offsetX = (-150..70).random().toFloat()
                    offsetY = (-150..50).random().toFloat()
                }

                is Archer -> {
                    offsetX = (-200..80).random().toFloat()
                    offsetY = (-200..70).random().toFloat()
                }
            }

            var targetX = target.x + screenSize.dpToFloat(target.width / 2) + offsetX
            var targetY = target.y + screenSize.dpToFloat(target.height / 2) + offsetY

            if (goblinsTnt.hasTarget == castle.id) {
                targetX =
                    goblinsTnt.destination.x
                targetY =
                    goblinsTnt.destination.y - screenSize.dpToFloat(target.height) + offsetY
            }

            tntExplosion.destination.x = targetX
            tntExplosion.destination.y = targetY
            tntExplosion.zIndex.floatValue = target.zIndex.floatValue + 1

            tntExplosion.speedAttack =
                (vectorAttack.lengthToTarget / tntExplosion.timeAttack).toInt()

            tntExplosion.movingJob = CoroutineScope(Dispatchers.Main).launch {
                delay(180)
                bullets.add(tntExplosion)
                delay(300)
                animationLevel.idleTnt(goblinsTnt, true)

                while (!tntExplosion.reachDest) {
                    delay(100)
                }
                onCollide(goblinsTnt, target, tntExplosion)
            }
        }
    }

    private suspend fun onCollide(goblinsTnt: Actor, target: Actor, tntExplosion: TntExplosion) {

        if (collisions.checkCollisionRound(tntExplosion, target)
            || goblinsTnt.hasTarget == castle.id
        ) {
            hitLoop(tntExplosion, target, tntExplosion)
        }

        tntExplosion.path.clear()
        animationLevel.explosion(tntExplosion) {
            tntExplosion.onDestroy = true
            tntExplosion.zIndex.floatValue = 0F
            bullets.remove(tntExplosion)
        }

        if (!target.onDestroy && !goblinsTnt.onDestroy) {
            longRangeAttack(goblinsTnt, target)
        } else {
            hitLoop(goblinsTnt, target)
        }
    }

    private fun getTntExplosive(goblinsTnt: BaseObject): TntExplosion {
        return objectBuilder.createTntExplosion(1, goblinsTnt)
    }

    private fun hitLoop(
        goblinsTnt: Actor,
        defense: Actor,
        tntExplosion: TntExplosion? = null,
    ) {
        if (goblinsTnt.lifeProgress.floatValue > 0 && defense.lifeProgress.floatValue > 0) {
            hit(goblinsTnt, defense, tntExplosion)
        } else {
            stopFightAttacker(goblinsTnt)
            onEndFight(goblinsTnt, defense)
        }
    }

    private fun onEndFight(goblinsTnt: Actor, defense: Actor) {

        if (goblinsTnt.lifeProgress.floatValue <= 0 && !goblinsTnt.onDestroy) {
            onDestroy(goblinsTnt)
        }
        if (defense.lifeProgress.floatValue <= 0 && !defense.onDestroy) {
            onDestroy(defense)
            animationLevel.fightEnd(defense)
        }
    }

    private fun stopFightAttacker(goblinsTnt: BaseObject) {
        animationLevel.fightEnd(goblinsTnt)
        if (!goblinsTnt.onDestroy) {
            goblinSurvival(goblinsTnt)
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
    private fun hit(goblinsTnt: Actor, defense: BaseObject, tntExplosion: TntExplosion? = null) {
        val hit = goblinsTnt.powerOfHit / defense.resist
        defense.lifeProgress.floatValue -= hit
        if (defense.lifeProgress.floatValue < 0.001) {
            defense.lifeProgress.floatValue = -1F
        }
    }

    private fun goToBridge(goblinsTnt: Actor, viewModelScope: CoroutineScope) {
        goblinsTnt.hasTarget = bridge.id
        bridge.slotsCloseAttack.firstOrNull()?.let { positionRightSlot ->
            travelController.addPath(bridge, goblinsTnt, positionRightSlot, false, true)
        }

        goblinsTnt.movingJob = viewModelScope.launch {
            travelController.goToTargetOnPath(
                goblinsTnt,
                oneStepCallback = { onStep(goblinsTnt, viewModelScope) })
            if (!goblinsTnt.onDestroy) {
                goInCastleArea(goblinsTnt, viewModelScope)
            }
        }
    }

    private fun onStep(goblinsTnt: Actor, viewModelScope: CoroutineScope) {
        if (!goblinsTnt.onDestroy && goblinsTnt.hasTarget == bridge.id) {

            travelController.choseTarget(goblinsTnt)
            if (goblinsTnt.hasTarget != bridge.id) {
                goblinsTnt.movingJob?.cancel()
                travelController.setPath(goblinsTnt, true)
                goblinsTnt.movingJob?.invokeOnCompletion {
                    move(goblinsTnt, viewModelScope)
                }
            }
        }
    }

    private fun goInCastleArea(goblinsTnt: Actor, viewModelScope: CoroutineScope) {

        goblinsTnt.hasTarget = castle.id
        bridge.slotsCloseAttack.lastOrNull()?.let { positionLeftSlot ->
            travelController.addPath(bridge, goblinsTnt, positionLeftSlot, true, true)
        }

        castle.slotsCloseAttack.firstOrNull()?.let { positionCastle ->
            travelController.addPath(
                castle, goblinsTnt, positionCastle, true,
            )
        }

        viewModelScope.launch {
            travelController.goToTargetOnPath(goblinsTnt)
            onFight(goblinsTnt)
        }
    }
}