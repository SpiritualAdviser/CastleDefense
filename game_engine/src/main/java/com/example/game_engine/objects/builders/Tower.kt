package com.example.game_engine.objects.builders

import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.unit.dp
import com.example.game_engine.R
import com.example.game_engine.core.animation.Sprite
import com.example.game_engine.core.animation.SpriteAnimation
import com.example.game_engine.objects.Actor
import com.example.game_engine.objects.support.CollisionPadding
import javax.inject.Inject

class Tower @Inject constructor(
    spriteAnimation: SpriteAnimation
) : Actor() {
    override var width = 70.dp
    override var height = 100.dp

    override var resist: Float = 180F
    override var powerOfHit: Int = 1

    override var assetImage: MutableIntState = mutableIntStateOf(R.drawable.tower_blue)
    override var maxActorsInDefenseSlot = 4
    override var sprite: Sprite? = null
//    override var sprite: Sprite? = spriteAnimation.getSprite("bg_close_brick.json")

    override var collisionPadding: CollisionPadding =
        CollisionPadding(
            start = (-30).dp,
            top = 20.dp,
            end = (-30).dp,
            down = (-30).dp,
            radius = 20.dp
        )

    override var paddingTargetSlot: CollisionPadding =
        CollisionPadding(
            start = 15.dp,
            top = 0.dp,
            end = 15.dp,
            down = 0.dp,
            radius = 0.dp
        )

    override var paddingZIndex: CollisionPadding =
        CollisionPadding(
            start = 0.dp,
            top = 95.dp,
            end = 0.dp,
            down = 0.dp,
            radius = 0.dp
        )
}