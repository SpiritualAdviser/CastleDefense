package com.example.levels_game.supportView

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.levels_game.R
import com.example.levels_game.models.LevelModel

@Composable
fun PlayerName(levelModel: LevelModel = hiltViewModel()) {
    Box(
        contentAlignment = Alignment.Center
    ) {
        Image(
            modifier = Modifier.size(170.dp, 33.dp),
            painter = painterResource(R.drawable.ribbonblue),
            contentDescription = "ribbonBlue",
            contentScale = ContentScale.FillBounds
        )
        Row(
            Modifier.offset(y = (-5).dp),

            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                modifier = Modifier.width(100.dp),
                textAlign = TextAlign.Center,
                text = levelModel.playerName.value,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1
            )
        }
    }
}
