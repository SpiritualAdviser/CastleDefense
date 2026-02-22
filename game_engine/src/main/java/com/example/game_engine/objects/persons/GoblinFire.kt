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

class GoblinFire @Inject constructor(
    val  spriteAnimation: SpriteAnimation
) : Actor() {
    override var x by mutableFloatStateOf(0f)
    override var y by mutableFloatStateOf(0f)
    override var width = 100.dp
    override var height = 100.dp
    override var assetImage: MutableIntState = mutableIntStateOf(R.drawable.goblinfire)

    override var sprite: Sprite? = spriteAnimation.getSprite("torch_red.json")

    override var resist: Float = 200F
    override var powerOfHit: Int = 3
    override var timeAttack: Float = 1F
    override var speed: Int = 50

    override var collisionPadding: CollisionPadding =
        CollisionPadding(start = 20.dp, top = 60.dp, end = 20.dp, down = 0.dp, radius = 20.dp)

    override var paddingZIndex: CollisionPadding =
        CollisionPadding(
            start = 0.dp,
            top = 85.dp,
            end = 0.dp,
            down = 0.dp,
            radius = 0.dp
        )

}

