package com.example.game_engine.objects.support

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class CollisionPadding(
    var top: Dp = 0.dp,
    var start: Dp = 0.dp,
    var end: Dp = 0.dp,
    var down: Dp = 0.dp,
    var radius: Dp = 0.dp,
    var radiusWithBarrier: Float = 0f,
    )

