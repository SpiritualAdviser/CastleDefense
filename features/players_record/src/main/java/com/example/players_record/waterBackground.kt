package com.example.players_record

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.players_record.theme.water

@Composable
fun WaterBackground() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(water),
        contentAlignment = Alignment.Center
    ) {
        BattleBackground()
    }
}

@Composable
fun BattleBackground() {
    Image(
        modifier = Modifier.fillMaxHeight(),
        painter = painterResource(R.drawable.mainbg),
        contentDescription = "main bg",
        contentScale = ContentScale.FillHeight
    )
}