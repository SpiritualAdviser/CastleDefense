package com.example.game_engine.objects.persons

import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.example.game_engine.R
import com.example.game_engine.core.animation.Sprite
import com.example.game_engine.core.animation.SpriteAnimation
import com.example.game_engine.objects.Actor
import com.example.game_engine.objects.support.CollisionPadding
import javax.inject.Inject

class Tnt @Inject constructor(
    val spriteAnimation: SpriteAnimation
) : Actor() {
    override var x by mutableFloatStateOf(0f)
    override var y by mutableFloatStateOf(0f)
    override var width = 70.dp
    override var height = 60.dp
    override var assetImage: MutableIntState = mutableIntStateOf(R.drawable.goblinfire)

    override var sprite: Sprite? = spriteAnimation.getSprite("tnt_purple.json")

    override var resist: Float = 180F
    override var powerOfHit: Int = 30
    override var timeAttack: Float = 1F
    override var speed: Int = 60

    override var collisionPadding: CollisionPadding =
        CollisionPadding(start = 10.dp, top = 40.dp, end = 15.dp, down = 0.dp, radius = 20.dp)

    override var paddingZIndex: CollisionPadding =
        CollisionPadding(
            start = 0.dp,
            top = 58.dp,
            end = 0.dp,
            down = 0.dp,
            radius = 0.dp
        )

}