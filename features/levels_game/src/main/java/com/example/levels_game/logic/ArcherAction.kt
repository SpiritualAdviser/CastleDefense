package com.example.levels_game.logic

import androidx.compose.runtime.snapshots.SnapshotStateList
import com.example.towerdefense.R
import com.example.towerdefense.core.collisions.Collisions
import com.example.towerdefense.core.sound.SoundController
import com.example.towerdefense.core.travelPath.DirectionHelper
import com.example.towerdefense.core.travelPath.TravelController
import com.example.towerdefense.helper.ObjectBuilder
import com.example.towerdefense.helper.ScreenSize
import com.example.towerdefense.objects.BaseObject
import com.example.towerdefense.objects.Actor
import com.example.towerdefense.objects.builders.Tower
import com.example.towerdefense.objects.bulets.Arrow
import com.example.towerdefense.objects.persons.Archer
import com.example.towerdefense.objects.persons.GoblinFire
import com.example.towerdefense.objects.persons.Tnt
import com.example.towerdefense.objects.support.ShootDirection
import com.example.towerdefense.objects.support.Step
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

class ArcherAction @Inject constructor(
    private val travelController: TravelController,
    private val directionHelper: DirectionHelper,
    private val animationLevel: AnimationLevel,
    private val objectBuilder: ObjectBuilder,
    private val screenSize: ScreenSize,
    private val collisions: Collisions,
    private val soundController: SoundController
) {
    private var archers = mutableListOf<Actor>()
    private var targets = mutableListOf<Actor>()
    private lateinit var bullets: SnapshotStateList<Actor>

    private var socket: Actor? = null
    private var plugin: Actor? = null


    fun start(
        archers: SnapshotStateList<Actor>,
        enemies: MutableList<Actor>,
        bullets: SnapshotStateList<Actor>
    ) {
        this.archers = archers
        targets = enemies
        this.bullets = bullets
    }

    suspend fun runLogic() {

        archers.forEach { archer ->
            if (archer.hasTarget == null && !archer.onDestroy) {
                travelController.choseDefenseTarget(archer, targets)
                archer.hasTarget?.let {
                    onFight(archer)
                }
            }
        }
    }

    private suspend fun onFight(archer: Actor) {
        val target = targets.find { it.id == archer.hasTarget && !it.onDestroy }

        if (target != null) {
            longRangeAttack(archer, target)
        } else {
            archer.hasTarget = null
        }
    }

    private suspend fun longRangeAttack(archer: Actor, target: Actor) {
        val vectorAttack = getVectorToTarget(archer, target)
        animationLevel.fightDefenseLongAttack(archer, vectorAttack) {
            if (!target.onDestroy) {
                onShot(archer, target, vectorAttack)
                soundController.arrowSound()
            } else {
                hitLoop(archer, target)
            }
        }
    }

    private fun getVectorToTarget(archer: BaseObject, target: BaseObject): ShootDirection {
        val targetPosition = Step(target.x, target.y)
        val direction = directionHelper.getShootDirection(archer, targetPosition)
        return direction
    }

    private fun onShot(archer: Actor, target: Actor, vectorAttack: ShootDirection?) {
        if (target.onDestroy) {
            animationLevel.fightEnd(archer)
            hitLoop(archer, target)
            return
        }

        vectorAttack?.let {
            val newVectorAttack = getVectorToTarget(archer, target)
            if (vectorAttack !== newVectorAttack) {
                changeShootDirection(archer, target, newVectorAttack)
            }

            var offsetX = 0F
            var offsetY = 0F

            val arrow = getArrow(archer)
            when (target) {
                is GoblinFire -> {
                    offsetX = (-40..10).random().toFloat()
                    offsetY = (-10..10).random().toFloat()
                }

                is Tnt -> {
                    offsetX = (-30..20).random().toFloat()
                    offsetY = (-10..10).random().toFloat()
                }
            }

            val targetX = target.x + screenSize.dpToFloat(target.width / 2) + offsetX
            val targetY = target.y + screenSize.dpToFloat(target.height / 2) + offsetY

            arrow.destination.x = targetX
            arrow.destination.y = targetY
            arrow.angle.floatValue = newVectorAttack.cornerDegrees
            arrow.zIndex.floatValue = archer.yGlobal

            arrow.speedAttack = (vectorAttack.lengthToTarget / arrow.timeAttack).toInt()

            bullets.add(arrow)

            arrow.movingJob = CoroutineScope(Dispatchers.IO).launch {
                while (!arrow.reachDest) {
                    delay(100)
                }
                onCollide(archer, target, arrow)
            }
        }
    }

    private suspend fun onCollide(archer: Actor, target: Actor, arrow: Arrow) {

        if (collisions.checkCollisionRound(arrow, target)) {
            hitLoop(archer, target, arrow)
            arrow.path.clear()
            bullets.remove(arrow)
        } else {
            arrow.onDestroy = true
            arrow.zIndex.floatValue = 0F
            arrow.assetImage.intValue = R.drawable.arrow_broken
            delay(2000)
            bullets.remove(arrow)
        }
    }

    private fun getArrow(archer: BaseObject): Arrow {
        return objectBuilder.createArrow(1, archer)
    }

    private fun changeShootDirection(
        actor: Actor,
        target: Actor,
        newVectorAttack: ShootDirection
    ) {
        animationLevel.fightDefenseLongAttack(actor, newVectorAttack) {
            onShot(actor, target, newVectorAttack)
        }
    }

    private fun hitLoop(
        archer: Actor,
        defense: Actor,
        arrow: Arrow? = null,
    ) {
        if (archer.lifeProgress.floatValue > 0 && defense.lifeProgress.floatValue > 0) {
            hit(archer, defense, arrow)
        } else {
            stopFightAttacker(archer)
            onEndFight(archer, defense)
        }
    }

    private fun onEndFight(archer: Actor, defense: Actor) {

        if (archer.lifeProgress.floatValue <= 0 && !archer.onDestroy) {
            onDestroy(archer)
        }
        if (defense.lifeProgress.floatValue <= 0 && !defense.onDestroy) {
            onDestroy(defense)
            animationLevel.fightEnd(defense)
        }
    }

    private fun onDestroy(destroyed: Actor) {
        destroyed.onDestroy = true
        destroyed.zIndex.floatValue = 0F
        onDead(destroyed)
    }

    private fun onDead(destroyed: Actor) {
        destroyed.showLifeIndicator.value = false
        animationLevel.dead(destroyed)
    }

    private fun stopFightAttacker(archer: Actor) {
        animationLevel.fightEnd(archer)
        if (!archer.onDestroy) {
            archerSurvival(archer)
        }
    }

    private fun archerSurvival(archer: Actor) {
        animationLevel.idle(archer, true)
        archer.hasTarget = null
    }

    @Synchronized
    private fun hit(archer: Actor, defense: BaseObject, arrow: Arrow? = null) {
        val powerBullet = arrow?.powerOfHit ?: 0
        val hit = (archer.powerOfHit + powerBullet) / defense.resist
        defense.lifeProgress.value -= hit
        if (defense.lifeProgress.floatValue < 0.001) {
            defense.lifeProgress.floatValue = -1F
        }
    }

    fun onArcherDrag(
        archer: Archer,
        tower: Actor?,
        inBattleArea: Boolean,
    ): Boolean {
        var inFreeArea = tintArcher(archer, inBattleArea, tower)

        when (tower) {
            is Tower -> {
                if (this.socket !== tower) {
                    resetSocket(archer)
                }

                if (tower.numberActorsInDefenseSlot < tower.maxActorsInDefenseSlot) {
                    this.socket = tower
                    tower.defenseOverlay.value = archer
                    archer.defenseSlot = tower
                    inFreeArea = true
                }
            }

            else -> resetSocket(archer)
        }

        return inFreeArea
    }

    private fun tintArcher(archer: Archer, inBattleArea: Boolean, defense: Actor?): Boolean {
        if (defense != null || !inBattleArea) {
            archer.needTint.value = true
            return false
        } else {
            archer.needTint.value = false
            return true
        }
    }

    private fun resetSocket(archer: Archer) {
        this.socket?.defenseOverlay?.value = null
        archer.defenseSlot = null
        this.socket = null
    }
}