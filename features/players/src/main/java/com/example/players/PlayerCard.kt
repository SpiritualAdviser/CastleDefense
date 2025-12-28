package com.example.players

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.roomData.PlayerEntity

@Composable
fun PlayerCard(player: PlayerEntity, playerModel: PlayerModel) {
    Box{
        PlayerBackground()
        PlayerInfo(player, playerModel)
    }
}

@Composable
fun PlayerBackground() {
    Image(
        modifier = Modifier
            .fillMaxWidth()
            .height(53.dp),
        painter = painterResource(R.drawable.playersbanner),
        contentDescription = "main bg",
        contentScale = ContentScale.FillBounds
    )
}

@Composable
fun PlayerInfo(player: PlayerEntity, playerModel: PlayerModel) {
    Row(
        modifier = Modifier
            .clickable(onClick = {
                playerModel.setActivePlayerOnGame(player)
            })
            .clip(RoundedCornerShape(5.dp))
            .padding(start = 25.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Filled.AccountBox,
            contentDescription = "player",
            tint = if (player.isActive) {
                colorResource(R.color.activePlayerIcon)
            } else {
                colorResource(R.color.inactivePlayerIcon)
            }
        )

        Row {
            Text(
                player.playerName, fontSize = 18.sp, color = colorResource(R.color.black),
                maxLines = 1,
                modifier = Modifier.fillMaxWidth(.2F),
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "score: ${player.achievements}",
                fontSize = 18.sp,
                color = colorResource(R.color.black)
            )
        }

        Row(
            Modifier.fillMaxSize().padding(end = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            if (player.isActive) {
                Icon(
                    Icons.Filled.Check,
                    tint = colorResource(R.color.activePlayerIcon),
                    contentDescription = "activePlayer",
                )
            }

            IconButton(
                onClick = { playerModel.deletePlayer(player) },
            ) {
                Icon(Icons.Filled.Delete, contentDescription = "delete player")
            }
        }
    }
}