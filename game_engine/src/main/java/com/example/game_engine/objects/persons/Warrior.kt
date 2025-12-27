package com.example.game_engine.objects.persons

import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.unit.dp
import com.example.game_engine.R
import com.example.game_engine.core.animation.Sprite
import com.example.game_engine.core.animation.SpriteAnimation
import com.example.game_engine.objects.Actor
import com.example.game_engine.objects.support.CollisionPadding
import javax.inject.Inject

class Warrior @Inject constructor(
    val  spriteAnimation: SpriteAnimation
) : Actor() {
    override var width = 130.dp
    override var height = 100.dp
    override var assetImage: MutableIntState = mutableIntStateOf(R.drawable.warrior)
    override var sprite: Sprite? = spriteAnimation.getSprite("warrior_red.json")

    override var resist: Float = 160F
    override var powerOfHit: Int = 6
    override var timeAttack: Float = 1F
    override var speed: Int = 40

    override var collisionPadding: CollisionPadding =
        CollisionPadding(start = 0.dp, top = 25.dp, end = 0.dp, down = 0.dp, radius = 20.dp)

    override var paddingTargetSlot: CollisionPadding =
        CollisionPadding(
            start = 45.dp,
            top = 0.dp,
            end = 45.dp,
            down = 25.dp,
            radius = 0.dp
        )

    override var paddingZIndex: CollisionPadding =
        CollisionPadding(
            start = 0.dp,
            top = 80.dp,
            end = 0.dp,
            down = 0.dp,
            radius = 0.dp
        )
}