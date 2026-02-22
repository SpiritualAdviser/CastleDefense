package com.example.game_engine.objects.bulets

import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.unit.dp
import com.example.game_engine.R
import com.example.game_engine.core.animation.Sprite
import com.example.game_engine.core.animation.SpriteAnimation
import com.example.game_engine.objects.Actor
import javax.inject.Inject

class TntExplosion @Inject constructor(
    val spriteAnimation: SpriteAnimation
) : Actor() {
    override var width = 70.dp
    override var height = 70.dp
    override var assetImage: MutableIntState = mutableIntStateOf(R.drawable.archer)

    override var sprite: Sprite? = spriteAnimation.getSprite("explosions.json")
    override var resist: Float = 20F
    override var powerOfHit: Int = 20
    override var speedAttack: Int = 100
    override var timeAttack: Float = 0.2F
}