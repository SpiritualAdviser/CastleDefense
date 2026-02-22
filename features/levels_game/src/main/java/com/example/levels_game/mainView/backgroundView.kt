package com.example.levels_game.mainView

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.levels_game.R
import com.example.levels_game.models.LevelModel
import com.example.levels_game.theme.water

@Composable
fun Background() {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(water)
          .padding(5.dp, 20.dp, 0.dp, 5.dp),
        horizontalArrangement = Arrangement.spacedBy(0.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        CastleBg()
        FieldBg()
    }
    Bridge()
}

@Composable
fun CastleBg() {
    Box(
        modifier = Modifier
            .width(200.dp)
            .fillMaxHeight()
            .paint(
                painter = painterResource(R.drawable.castlearea),
                contentScale = ContentScale.FillBounds
            ),
    )
}

@Composable
fun FieldBg() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 5.dp)
            .paint(
                painter = painterResource(R.drawable.fieldarea),
                contentScale = ContentScale.FillBounds
            ),
    )
}

@Composable
fun Bridge(levelModel: LevelModel = hiltViewModel()) {
    Box(
        Modifier
            .offset(levelModel.bridgeXDp, levelModel.bridgeYDp)
            .size(levelModel.bridge.width, levelModel.bridge.height)
            .onPlaced { levelModel.onPlacedBridge(it) }
            .paint(
                painter = painterResource(levelModel.bridge.assetImage.intValue),
                contentScale = ContentScale.FillWidth
            )
    )
}