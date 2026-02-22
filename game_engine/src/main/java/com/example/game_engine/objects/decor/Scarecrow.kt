package com.example.game_engine.objects.decor

import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.unit.dp
import com.example.game_engine.R
import com.example.game_engine.core.animation.SpriteAnimation
import com.example.game_engine.objects.Actor
import com.example.game_engine.objects.support.CollisionPadding
import javax.inject.Inject


class Scarecrow @Inject constructor(
    val spriteAnimation: SpriteAnimation
) : Actor() {
    override var width = 65.dp
    override var height = 80.dp
    override var resist: Float = 500F
    override var assetImage: MutableIntState = mutableIntStateOf(R.drawable.scarecrow)

    override var collisionPadding: CollisionPadding =
        CollisionPadding(start = 30.dp, top = 80.dp, end = 30.dp, down = 0.dp, radius = 5.dp)

    override var paddingZIndex: CollisionPadding =
        CollisionPadding(
            start = 0.dp,
            top = 80.dp,
            end = 0.dp,
            down = 0.dp,
            radius = 0.dp
        )

}