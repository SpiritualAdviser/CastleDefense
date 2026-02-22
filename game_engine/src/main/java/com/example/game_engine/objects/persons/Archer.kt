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

class Archer @Inject constructor(
    val spriteAnimation: SpriteAnimation
) : Actor() {
    override var width = 70.dp
    override var height = 85.dp
    override var assetImage: MutableIntState = mutableIntStateOf(R.drawable.archer)

    override var sprite: Sprite? = spriteAnimation.getSprite("archer_purlple.json")

    override var resist: Float = 100F
    override var powerOfHit: Int = 1
    override var speedAttack: Int = 5
    override var timeAttack: Float = 1F

    override var collisionPadding: CollisionPadding =
        CollisionPadding(start = (-20).dp, top = 20.dp, end = (-15).dp, down = (-20).dp, radius = 20.dp)

    override var paddingTargetSlot: CollisionPadding =
        CollisionPadding(
            start = 20.dp,
            top = 0.dp,
            end = 30.dp,
            down = 10.dp,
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