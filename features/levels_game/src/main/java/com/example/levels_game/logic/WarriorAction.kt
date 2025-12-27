package com.example.levels_game.logic

import androidx.compose.runtime.snapshots.SnapshotStateList
import com.example.levels_game.logic.AnimationLevel
import com.example.towerdefense.core.sound.SoundController
import com.example.towerdefense.core.travelPath.TravelController
import com.example.towerdefense.objects.BaseObject
import com.example.towerdefense.objects.Actor
import javax.inject.Inject

class WarriorAction @Inject constructor(
    private val travelController: TravelController,
    private val animationLevel: AnimationLevel,
    private val soundController: SoundController
) {

    private var warriors = mutableListOf<Actor>()
    private var targets = mutableListOf<Actor>()

    fun start(warriors: SnapshotStateList<Actor>, enemies: MutableList<Actor>) {
        this.warriors = warriors
        targets = enemies
    }

    suspend fun runLogic() {

        warriors.forEach { warrior ->
            if (warrior.hasTarget == null && !warrior.onDestroy) {
                travelController.choseDefenseTarget(warrior, targets)
                warrior.hasTarget?.let {
                    onFight(warrior)
                }
            }
        }
    }

    private suspend fun onFight(warrior: Actor) {
        val target = targets.find { it.id == warrior.hasTarget && !it.onDestroy }

        if (target != null) {
            closeRangeAttack(warrior, target)
            soundController.cutSword()
        } else {
            warrior.hasTarget = null
        }
    }

    private suspend fun closeRangeAttack(warrior: Actor, target: Actor) {
        if (!target.onDestroy) {
            animationLevel.fightDefenseCloseAttack(
                warrior, target,
                hitLoop = { hitLoop(warrior, target) },
            )
        }
    }


    private fun hitLoop(
        warrior: Actor,
        target: Actor,
    ) {
        if (warrior.lifeProgress.floatValue > 0 && target.lifeProgress.floatValue > 0) {
            hit(warrior, target)
        } else {
            stopFightAttacker(warrior)
            onEndFight(warrior, target)
        }
    }

    private fun onEndFight(warrior: Actor, target: Actor) {

        if (warrior.lifeProgress.floatValue <= 0 && !warrior.onDestroy) {
            onDestroy(warrior)
        }
        if (target.lifeProgress.floatValue <= 0 && !target.onDestroy) {
            onDestroy(target)
            animationLevel.fightEnd(target)
        }
    }

    private fun stopFightAttacker(warrior: Actor) {
        animationLevel.fightEnd(warrior)
        if (!warrior.onDestroy) {
            warriorSurvival(warrior)
        }
    }

    private fun warriorSurvival(warrior: Actor) {
        animationLevel.idle(warrior)
        warrior.hasTarget = null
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

    @Synchronized
    private fun hit(warrior: Actor, defense: BaseObject) {
        val hit = warrior.powerOfHit / defense.resist
        defense.lifeProgress.value -= hit
    }

}