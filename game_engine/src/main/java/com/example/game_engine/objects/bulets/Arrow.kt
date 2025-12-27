package com.example.game_engine.objects.bulets

import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.unit.dp
import com.example.game_engine.R
import com.example.game_engine.objects.Actor
import com.example.game_engine.objects.support.CollisionPadding

class Arrow : Actor() {
    override var assetImage: MutableIntState = mutableIntStateOf(R.drawable.arrow)
    override var width = 30.dp
    override var height = 6.dp
    override var powerOfHit: Int = 1
    override var timeAttack: Float = 1.7F
    val delaySynchronizeAnimation = 20

    override var collisionPadding: CollisionPadding =
        CollisionPadding(start = 15.dp, top = 0.dp, end = 0.dp, down = 0.dp, radius = 15.dp)
}