package com.example.game_engine.objects.decor

import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.unit.dp
import com.example.game_engine.R
import com.example.game_engine.core.animation.SpriteAnimation
import com.example.game_engine.objects.Actor
import com.example.game_engine.objects.support.CollisionPadding
import javax.inject.Inject


class Mushroom @Inject constructor(
    val  spriteAnimation: SpriteAnimation
) : Actor() {
    override var width = 30.dp
    override var height = 30.dp
    override var resist: Float = 500F

    override var assetImage: MutableIntState = mutableIntStateOf(R.drawable.mushroom)
    override var paddingZIndex: CollisionPadding =
        CollisionPadding(
            start = 0.dp,
            top = 27.dp,
            end = 0.dp,
            down = 0.dp,
            radius = 0.dp
        )
}