package com.example.players_record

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
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun Records(recordsModel: RecordsModel = hiltViewModel()) {
    BackHandler {
        recordsModel.goToHomeScreen()
    }
    WaterBackground()
    Column(
        modifier = Modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        PlayersList(recordsModel)
        Spacer(Modifier.size(15.dp))
        UpdatePlayerButton()
    }
    RecordsNaviBar(recordsModel)
}

@Composable
fun PlayersList(recordsModel: RecordsModel) {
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
            text = "RECORDS",
        )
    }
    Spacer(Modifier.size(4.dp))
    LazyColumn(
        Modifier
            .fillMaxWidth(0.50f)
            .fillMaxHeight(0.7f)
            .clip(RoundedCornerShape(5.dp))
            .background(colorResource(R.color.playersBgBlock))
            .border(1.dp, Color.Black, shape = RoundedCornerShape(5.dp))
            .padding(5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items = recordsModel.getAllPlayers()) {
            RecordCard(it, recordsModel)
        }
    }
}

@Composable
fun UpdatePlayerButton(
    recordsModel: RecordsModel = hiltViewModel(),
) {
    IconButton(
        onClick = {
            recordsModel.updatePlayers()
        },
        modifier = Modifier
            .size(140.dp, 25.dp)
            .paint(
                painter = painterResource(R.drawable.yellow),
                contentScale = ContentScale.FillBounds
            )
    ) {
        Text(
            modifier = Modifier.offset(y = (-3).dp),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            text = "Update Player",
        )
    }
}



