package com.example.levels_game.logic

import com.example.towerdefense.core.sound.SoundController
import com.example.towerdefense.core.state.State
import com.example.towerdefense.objects.BaseObject
import com.example.towerdefense.objects.Actor
import com.example.towerdefense.objects.support.Position
import com.example.towerdefense.objects.support.ShootDirection
import com.example.towerdefense.objects.support.StringDirection
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import javax.inject.Inject

class AnimationLevel @Inject constructor(
    private val state: State,
    private val soundController: SoundController
) {

    suspend fun animationMoving(enemy: Actor) {
        state.directionMoving.filter { it.second == enemy.id }
            .collect {
                val animationName = when (it.first) {
                    Position.NONE -> "Idle"
                    Position.LEFT -> "Run_Left"
                    Position.UP -> "Idle"
                    Position.RIGHT -> "Run_Right"
                    Position.DOWN -> "Idle"
                }
                enemy.sprite?.apply {
                    keepActive = true
                    runAnimation(animationName, loop = true)
                }
            }
    }

    suspend fun fightEnemy(enemy: Actor, hitLoop: () -> Unit) {
        val nameAnimation = when (enemy.destination.slotPosition) {
            Position.NONE -> "Idle"
            Position.LEFT -> "Attack_Right"
            Position.UP -> "Idle"
            Position.RIGHT -> "Attack_Left"
            Position.DOWN -> "Attack_Up"
        }
        enemy.sprite?.apply {
            runAnimation(nameAnimation, onEndAnimationCallback = hitLoop, loop = true)
        }
    }

    fun fightDefenseLongAttack(
        defense: BaseObject,
        vectorAttack: ShootDirection,
        hitLoop: () -> Unit
    ) {

        val nameAnimation = when (vectorAttack.direction) {
            StringDirection.LEFT_UP -> "Shoot Left Up"
            StringDirection.LEFT_DOWN -> "Shoot Left Down"
            StringDirection.RIGHT_UP -> "Shoot Right Up"
            StringDirection.RIGHT_DOWN -> "Shoot Right Down"
            StringDirection.LEFT -> "Shoot Left"
            StringDirection.RIGHT -> "Shoot Right"
            StringDirection.UP -> "Shoot Up"
            StringDirection.DOWN -> "Shoot Down"
        }

        defense.sprite?.apply {
            runAnimation(nameAnimation, onEndAnimationCallback = hitLoop, loop = false)
        }
    }

    fun fightDefenseCloseAttack(
        defense: BaseObject,
        enemy: Actor,
        hitLoop: () -> Unit,
    ) {
        val nameAnimation = when (enemy.destination.slotPosition) {
            Position.NONE -> "Idle"
            Position.LEFT -> "Attack_Left"
            Position.UP -> "Idle"
            Position.RIGHT -> "Attack_Right"
            Position.DOWN -> "Attack_Down"
        }

        defense.sprite?.apply {
            runAnimation(
                nameAnimation,
                onEndAnimationCallback = hitLoop,
                loop = true
            )
        }
    }

    fun fightTntEnemy(
        defense: BaseObject,
        vectorAttack: ShootDirection,
        hitLoop: () -> Unit
    ) {

        val nameAnimation = when (vectorAttack.direction) {
            StringDirection.LEFT_UP -> "Attack_Left"
            StringDirection.LEFT_DOWN -> "Attack_Left"
            StringDirection.RIGHT_UP -> "Attack_Right"
            StringDirection.RIGHT_DOWN -> "Attack_Right"
            StringDirection.LEFT -> "Attack_Left"
            StringDirection.RIGHT -> "Attack_Right"
            StringDirection.UP -> "Attack_Left"
            StringDirection.DOWN -> "Attack_Left"
        }

        defense.sprite?.apply {
            runAnimation(nameAnimation, onStartAnimationCallback = hitLoop, loop = false)
        }
    }

    fun fightEnd(item: BaseObject) {
        item.sprite?.apply {
            resetCallbacks()
        }
    }

    fun setAnimation(enemy: Actor, nameAnimation: String, isLoop: Boolean) {
        enemy.sprite?.runAnimation(nameAnimation, loop = isLoop)
    }

    fun idle(enemy: BaseObject, loop: Boolean = false) {
        enemy.sprite?.resetCallbacks()
        enemy.sprite?.runAnimation("Idle", loop = loop)
    }

    fun idleTnt(enemy: BaseObject, loop: Boolean = false) {
        enemy.sprite?.let {
            val animationName = when (it.nameAnim) {
                "Run_Right" -> "IdleRight"
                "Attack_Right" -> "IdleRight"
                else -> "IdleLeft"
            }
            enemy.sprite?.resetCallbacks()
            enemy.sprite?.runAnimation(animationName, loop = loop)
        }
    }

    fun explosion(enemy: BaseObject, endExplosion: () -> Unit) {
        enemy.sprite?.resetCallbacks()
        enemy.sprite?.runAnimation("Explosion", onEndAnimationCallback = endExplosion, loop = false)
        soundController.explosion()
    }

    fun dead(item: Actor, loop: Boolean = false) {
        item.sprite?.apply {
            resetCallbacks()
            runAnimation("Dead", loop = loop)
        }
        CoroutineScope(Dispatchers.IO).launch {
            state.emitOnDeadAddScore(item)
            delay(4000)
            buried(item)
        }.invokeOnCompletion {
            stopAll(item)
        }
    }

    private suspend fun buried(item: Actor) {
        item.sprite?.apply {
            resetCallbacks()
            runAnimation("Buried", loop = false)
        }
        delay(2000)
        state.emitOnDead(item)
    }


    fun setImageOnDestroy(target: BaseObject, image: Int) {
        target.assetImage.intValue = image
    }

    fun stopAll(item: Actor) {
        item.sprite?.apply {
            resetCallbacks()
            stopAnimation()
        }
        item.animationJob?.cancel()
        item.movingJob?.cancel()
    }
}