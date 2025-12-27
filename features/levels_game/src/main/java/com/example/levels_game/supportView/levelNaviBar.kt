package com.example.levels_game.supportView

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.towerdefense.R
import com.example.levels_game.models.LevelModel
import com.example.towerdefense.config.GameConfig

@Composable
fun LevelNaviBar(levelModel: LevelModel) {
    Row(
        Modifier
            .padding(start = 25.dp, bottom = 20.dp)
            .fillMaxSize(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.Bottom,

        ) {
        ButtonSound(levelModel)
        Spacer(Modifier.width(width = 30.dp))
        ButtonClose(levelModel)
    }
}

@Composable
fun ButtonSound(levelModel: LevelModel) {
    IconToggleButton(
        checked = GameConfig.SOUND_MUTED, onCheckedChange = {
            levelModel.soundMute()
        },
        modifier = Modifier
            .size(20.dp)
            .paint(
                painter = if (GameConfig.SOUND_MUTED) painterResource(R.drawable.play_muted)
                else painterResource(R.drawable.play),
                contentScale = ContentScale.Fit
            )
    ) {}
}

@Composable
fun ButtonClose(levelModel: LevelModel) {
    IconButton(
        onClick = { levelModel.goToHomeScreen() },
        modifier = Modifier
            .size(20.dp)
            .paint(
                painter = painterResource(R.drawable.close),
                contentScale = ContentScale.Fit
            )
    )
    {}
}