package com.example.home_screen.mainMenu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.core.gameConfig.GameConfig
import com.example.home_screen.R

@Composable
fun ButtonNaviBar() {
    Row(
        Modifier
            .padding(start = 25.dp, bottom = 20.dp)
            .fillMaxSize(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        ButtonSound()
    }
}

@Composable
fun ButtonSound(mainMenuModel: MenuModel = hiltViewModel()) {
    IconToggleButton(
        checked = GameConfig.SOUND_MUTED, onCheckedChange = {
            mainMenuModel.soundMute()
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




