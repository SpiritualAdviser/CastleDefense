package com.example.players

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun PlayersScreen(playerModel: PlayerModel = hiltViewModel()) {
    val snackState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    BackHandler {
        playerModel.goToHomeScreen()
    }
    WaterBackground()
    Column(
        modifier = Modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        PlayersList(playerModel)
        Spacer(Modifier.size(10.dp))
        AddPlayer(playerModel, snackState, coroutineScope)
    }
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SnackbarHost(
            hostState = snackState,
        )
    }
    PlayersNaviBar(playerModel)
}

@Composable
fun PlayersList(playerModel: PlayerModel) {
    Box(contentAlignment = Alignment.Center) {
        Image(
            modifier = Modifier.size(170.dp, 40.dp),
            painter = painterResource(R.drawable.ribbonred),
            contentDescription = "bg",
            contentScale = ContentScale.FillBounds
        )
        Text(
            modifier = Modifier.offset(y = (-5).dp),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            text = "PLAYERS",
        )
    }
    Spacer(Modifier.size(4.dp))
    LazyColumn(
        Modifier
            .fillMaxWidth(0.50f)
            .fillMaxHeight(0.6f)
            .clip(RoundedCornerShape(5.dp))
            .background(colorResource(R.color.playersBgBlock))
            .border(1.dp, Color.Black, shape = RoundedCornerShape(5.dp))
            .padding(5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items = playerModel.allPlayers.value) {
            PlayerCard(it, playerModel)
        }
    }
}


@Composable
fun AddPlayer(
    playerModel: PlayerModel,
    snackState: SnackbarHostState,
    coroutineScope: CoroutineScope
) {
    CreatePlayerButton(playerModel, snackState, coroutineScope)
    Spacer(Modifier.size(4.dp))
    OutlinedTextField(
        value = playerModel.nameNewPlayer.value,
        onValueChange = { playerModel.setNameOnAddPlayer(it) },
        label = { Text("Enter name") },
        colors = TextFieldDefaults.colors(
            unfocusedContainerColor = colorResource(R.color.unfocusedTextFieldBg),
            focusedContainerColor = colorResource(R.color.focusedTextFieldBg),
        ),
        textStyle = TextStyle(
            fontSize = 20.sp,
        ),
    )
}

@Composable
fun CreatePlayerButton(
    playerModel: PlayerModel,
    snackState: SnackbarHostState,
    coroutineScope: CoroutineScope
) {


    IconButton(
        onClick = {
            playerModel.addPlayer()
            if (playerModel.nameNoEmpty) {
                coroutineScope.launch {
                    snackState.showSnackbar("Player Ready")
                }
            } else {
                coroutineScope.launch {
                    snackState.showSnackbar("Empty Name")
                }
            }
        },
        modifier = Modifier
            .size(130.dp, 30.dp)
            .paint(
                painter = painterResource(R.drawable.yellow),
                contentScale = ContentScale.FillBounds
            )
    ) {
        Text(
            modifier = Modifier.offset(y = (-3).dp),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            text = "Add Player",
        )
    }
}



