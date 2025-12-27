package com.example.game_engine.objects.builders

import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.unit.dp
import com.example.game_engine.R
import com.example.game_engine.objects.Actor
import java.util.UUID

class Bridge(
    override var id: String = UUID.randomUUID().toString(),
) : Actor() {
    override var width = 80.dp
    override var height = 40.dp
    override var assetImage: MutableIntState = mutableIntStateOf(R.drawable.bridge)

}