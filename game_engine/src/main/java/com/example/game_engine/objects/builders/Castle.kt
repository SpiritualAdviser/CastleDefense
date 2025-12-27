package com.example.game_engine.objects.builders

import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.unit.dp
import com.example.game_engine.R
import com.example.game_engine.objects.Actor

class Castle() : Actor(){
    override var width = 150.dp
    override var height = 110.dp
    override var resist: Float = 500F
    override var assetImage: MutableIntState = mutableIntStateOf(R.drawable.castlered)
}