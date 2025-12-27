package com.example.levels_game.logic

import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.unit.dp
import com.example.towerdefense.core.collisions.Collisions
import com.example.towerdefense.core.sound.SoundController
import com.example.towerdefense.core.state.State
import com.example.towerdefense.objects.Actor
import com.example.towerdefense.objects.BaseObject
import com.example.towerdefense.objects.builders.Tower
import com.example.towerdefense.objects.persons.Archer
import com.example.towerdefense.objects.persons.GoblinFire
import com.example.towerdefense.objects.persons.Tnt
import com.example.towerdefense.objects.persons.Warrior
import com.example.towerdefense.objects.support.Field
import com.example.towerdefense.objects.support.LevelOption
import kotlinx.coroutines.delay
import javax.inject.Inject

class LevelLogic @Inject constructor(
    private val state: State,
    private val gameOver: GameOver,
    private val soundController: SoundController,
    private val collisions: Collisions
) {
    private val priceWarrior: Int = 2
    private val priceArcher: Int = 4
    private val priceTower: Int = 7

    private val priceGoblinFire: Int = 3
    private val priceTnt: Int = 5

    fun addScore(actor: Actor, score: MutableIntState) {
        when (actor) {
            is GoblinFire -> {
                score.intValue += priceGoblinFire
                soundController.addScore()
            }

            is Tnt -> {
                score.intValue += priceTnt
                soundController.addScore()
            }

            else -> {}
        }
    }

    fun changeScore(score: MutableIntState, actor: Actor) {
        when (actor) {
            is Tower -> score.intValue -= priceTower
            is Archer -> score.intValue -= priceArcher
            is Warrior -> score.intValue -= priceWarrior
        }
        if (score.intValue < 0) {
            score.intValue = 0
        }
    }

    fun setAvailability(archer: Archer, tower: Tower, warrior: Warrior, score: Int) {
        when (score) {
            in 0 until 3 -> {
                archer.needTint.value = true
                tower.needTint.value = true
                warrior.needTint.value = true

                archer.canDrag = false
                tower.canDrag = false
                warrior.canDrag = false
            }

            in 3 until 5 -> {
                archer.needTint.value = true
                tower.needTint.value = true
                warrior.needTint.value = false

                archer.canDrag = false
                tower.canDrag = false
                warrior.canDrag = true
            }

            in 5 until 8 -> {
                archer.needTint.value = false
                tower.needTint.value = true
                warrior.needTint.value = false

                archer.canDrag = true
                tower.canDrag = false
                warrior.canDrag = true

            }

            else -> {
                archer.needTint.value = false
                tower.needTint.value = false
                warrior.needTint.value = false

                archer.canDrag = true
                tower.canDrag = true
                warrior.canDrag = true
            }
        }
//        soundReady(archer, tower, warrior)
    }

    fun checkIntoBattleArea(item: BaseObject, battleArea: Field): Boolean {
        return collisions.checkIntoArea(
            item,
            battleArea,
            item.xGlobal,
            item.yGlobal,
            usePadding = true
        )
    }

    fun getDefenseCollision(item: BaseObject, defenses: MutableList<Actor>): Actor? {
        val addRadius = when (item) {
            is Tower -> 35.dp
            else -> 25.dp
        }

        return defenses.find {
            !it.onDestroy && collisions.checkCollisionRound(
                item,
                it,
                item.xGlobal,
                item.yGlobal,
                it.xGlobal,
                it.yGlobal,
                useAddRadius = true,
                addRadius
            )
        }
    }

    suspend fun startTimer(startTimer: MutableIntState) {
        while (startTimer.intValue > 0) {
            delay(1000)
            startTimer.intValue--
        }
    }

    private fun soundReady(archer: Archer, tower: Tower, warrior: Warrior) {

        if (archer.needTint.value) {
            soundController.needPlayArcherReady = true
        } else {
            soundController.archerReady()
        }

        if (warrior.needTint.value) {
            soundController.needPlayWarriorReady = true
        } else {
            soundController.warriorReady()
        }

        if (tower.needTint.value) {
            soundController.needPlayBuildingReady = true
        } else {
            soundController.buildingReady()
        }
    }

    fun runLoopToCreateEnemy(delayToCreate: Long): LevelOption {
        val levelOption = LevelOption(0, 0, 0)

        when (delayToCreate) {
            in 0..10000 -> {
                levelOption.tntNumber = 2
                levelOption.goblinNumber = 3
                levelOption.delayToCreate = delayToCreate - 200
            }

            in 10000..14000 -> {
                levelOption.tntNumber = 2
                levelOption.goblinNumber = 4
                levelOption.delayToCreate = delayToCreate - 500
            }

            in 14000..23000 -> {
                levelOption.tntNumber = 1
                levelOption.goblinNumber = 4
                levelOption.delayToCreate = delayToCreate - 800
            }

            in 20000..24000 -> {
                levelOption.tntNumber = 1
                levelOption.goblinNumber = 3
                levelOption.delayToCreate = delayToCreate - 800
            }

            in 24000..28000 -> {
                levelOption.tntNumber = 1
                levelOption.goblinNumber = 2
                levelOption.delayToCreate = delayToCreate - 800
            }

            else -> {
                levelOption.tntNumber = 0
                levelOption.goblinNumber = 2
                levelOption.delayToCreate = delayToCreate - 600
            }
        }
        return levelOption
    }

    fun onDead(
        actor: Actor,
        enemies: MutableList<Actor>,
        defenses: MutableList<Actor>,
        goblinsFire: SnapshotStateList<Actor>,
        goblinsTnt: SnapshotStateList<Actor>,
        warriors: SnapshotStateList<Actor>,
        archers: SnapshotStateList<Actor>
    ) {

        when (actor) {
            is GoblinFire -> {
                enemies.remove(actor)
                val actorOnScene = goblinsFire.find { it.id == actor.id }
                actorOnScene?.let {
                    gameOver.stopActor(it)
                }
            }

            is Tnt -> {
                enemies.remove(actor)
                val actorOnScene = goblinsTnt.find { it.id == actor.id }
                actorOnScene?.let {
                    gameOver.stopActor(it)
                }
            }

            is Warrior -> {
                defenses.remove(actor)
                val actorOnScene = warriors.find { it.id == actor.id }
                actorOnScene?.let {
                    gameOver.stopActor(it)
                }
            }

            is Archer -> {
                defenses.remove(actor)
                val actorOnScene = archers.find { it.id == actor.id }
                actorOnScene?.let {
                    gameOver.stopActor(it)
                }
            }
        }
    }
}