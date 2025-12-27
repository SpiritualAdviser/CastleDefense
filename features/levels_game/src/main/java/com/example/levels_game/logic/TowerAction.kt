package com.example.levels_game.logic

import com.example.core.gameConfig.GameConfig
import com.example.core.sound.SoundController
import com.example.game_engine.objects.Actor
import com.example.game_engine.objects.builders.Castle
import com.example.game_engine.objects.builders.Tower
import com.example.levels_game.R
import javax.inject.Inject

class TowerAction @Inject constructor(
    private val animationLevel: AnimationLevel,
    private  val  soundController: SoundController
) {

    fun towerDestroy(tower: Actor) {
        animationLevel.setImageOnDestroy(tower, R.drawable.tower_destroyed)
        soundController.destroy()
        tower.showLifeIndicator.value = false
        val actorInDefSlot = tower.defenseSlot
        actorInDefSlot?.let {
            animationLevel.dead(it)
        }
    }

    fun addToDefenseSlot(item: Actor, tower: Tower, showOnScreenCallback: () -> Unit) {
        tower.defenseOverlay.value = null
        item.powerOfHit += tower.powerOfHit
        ++tower.numberActorsInDefenseSlot
        tower.resist += item.resist

        if (tower.defenseSlot == null) {
            tower.defenseSlot = item
            item.showLifeIndicator.value = false
            showOnScreenCallback()
        } else {
            val actorInTower = tower.defenseSlot

            if (actorInTower != null) {
                actorInTower.powerOfHit = tower.numberActorsInDefenseSlot * item.powerOfHit
                when (tower.numberActorsInDefenseSlot) {
                    1 -> tower.assetImage.intValue = R.drawable.tower_blue
                    2 -> tower.assetImage.intValue = R.drawable.tower_yellow
                    3 -> tower.assetImage.intValue = R.drawable.tower_red
                    4 -> tower.assetImage.intValue = R.drawable.tower_purple
                }
            }
        }
    }

    fun castleDestroy(item: Castle) {
        GameConfig.gameOver = true
        animationLevel.setImageOnDestroy(item, R.drawable.castle_destroyed)
    }
}
