package com.example.game_engine.core.travelPath

import com.example.core.gameConfig.GameConfig
import com.example.game_engine.objects.BaseObject
import com.example.game_engine.objects.Actor
import com.example.game_engine.objects.persons.Warrior
import javax.inject.Inject
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sqrt

class TargetOnDefense @Inject constructor() {

    fun choseWarriorTarget(warrior: Warrior) {
        warrior.hasTarget = warrior.isTarget.firstOrNull()
        warrior.hasTarget?.let {
            warrior.isTarget.remove(it)
        }
    }

    fun choseTarget(actor: Actor, enemies: MutableList<Actor>,) {
        val targetEnemy = getCloseEnemy(actor, enemies)
        targetEnemy?.let {
            onTarget(actor, it)
        }
    }

    private fun getCloseEnemy(defense: BaseObject, enemies:  MutableList<Actor>): Actor? {
        var distanceBetween = GameConfig.INIT_DISTANCE_BETWEEN
        var currentDistanceBetween = 0F
        var isTarget: Actor? = null

        enemies.forEach { enemy ->
            if (!enemy.onDestroy) {
                currentDistanceBetween = sqrt(
                    ((enemy.x - defense.x).pow(2)) + ((enemy.y - defense.y).pow(
                        2
                    ))
                )

                if (abs(currentDistanceBetween) < abs(distanceBetween)) {
                    distanceBetween = currentDistanceBetween
                    isTarget = enemy
                }
            }
        }
        return isTarget
    }

    private fun onTarget(actor: Actor, enemy: Actor) {
        actor.hasTarget = enemy.id
        enemy.isTarget.add(actor.id)
    }
}