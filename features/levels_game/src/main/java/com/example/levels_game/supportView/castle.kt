package com.example.levels_game.supportView

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.levels_game.R
import com.example.levels_game.mainView.Info
import com.example.levels_game.models.LevelModel

@Composable
fun Castle(levelModel: LevelModel = hiltViewModel()) {
    Column {
        if (levelModel.castle.showLifeIndicator.value) {
            val offsetX = 85
            val offsetY = levelModel.screenSize.dpToFloat((-3).dp)
            val modifier = Modifier
                .width(levelModel.castle.width - 40.dp)
                .offset { IntOffset(offsetX.toInt(), offsetY.toInt()) }
            Info(levelModel.castle, modifier)
        }
        Image(
            modifier = Modifier
                .offset(x = 12.dp, y = (0).dp)
                .size(levelModel.castle.width, levelModel.castle.height)
                .onPlaced { levelModel.onPlacedCastle(it) }
//                .border(2.dp, Color.Magenta)
                .clickable {
//                    levelModel.createEnemyOnLevel()
                },
            colorFilter = if (levelModel.castle.needTint.value) {
                ColorFilter.tint(Color.LightGray)
            } else {
                null
            },
            painter = painterResource(levelModel.castle.assetImage.intValue),
            contentDescription = stringResource(R.string.house_red),
            contentScale = ContentScale.FillBounds
        )

        Row(
            Modifier
                .width(levelModel.castle.width)
                .offset(x = 0.dp, y = -levelModel.tree.height + 50.dp)
//                .border(2.dp, Color.Magenta)
            ,
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Image(
                modifier = Modifier.size(levelModel.tree.width, levelModel.tree.height),
                painter = levelModel.tree.sprite?.getBitmapPainter()
                    ?: painterResource(levelModel.tree.assetImage.intValue),
                contentDescription = "tree",
            )
            Image(
                modifier = Modifier
                    .size(25.dp, 25.dp)
                    .offset(x = 20.dp, y = 10.dp),
                painter = painterResource(R.drawable.rocks),
                contentDescription = "tree",
            )
            Image(
                modifier = Modifier
                    .size(25.dp, 20.dp)
                    .offset(x = 0.dp, y = (-28).dp),
                painter = painterResource(R.drawable.bushs),
                contentDescription = "tree",
            )
        }
    }

}

@Composable
fun BuildArea() {
    Column(
        Modifier.offset(x = (-5).dp, y = (-20).dp),
        verticalArrangement = Arrangement.spacedBy((-5).dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BuildTower()
        Barracks()
    }
}

@Composable
fun Barracks(levelModel: LevelModel = hiltViewModel()) {
    Row(
        Modifier
            .offset(x = 18.dp, y = 0.dp),
        horizontalArrangement = Arrangement.spacedBy((-10).dp),
    ) {
        Archer(levelModel)
        Warrior(levelModel)
    }
}

@Composable
fun Archer(levelModel: LevelModel) {
    key(levelModel.archer.id) {
        Item(levelModel, levelModel.archer, "Archer", 60.dp, 60.dp, 10.dp)
    }
}

@Composable
fun Warrior(levelModel: LevelModel) {
    key(levelModel.warrior.id) {
        Item(levelModel, levelModel.warrior, "Warrior", 60.dp, 60.dp)
    }
}

@Composable
fun Tower(levelModel: LevelModel = hiltViewModel()) {
    key(levelModel.tower.id) {
        Item(
            levelModel, levelModel.tower, "Tower", 70.dp, 90.dp,
        )
    }
}

@Composable
fun BuildTower() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(1.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            modifier = Modifier
                .size(65.dp)
                .offset(y = 0.dp),
            painter = painterResource(R.drawable.housered),
            contentDescription = stringResource(R.string.house_red)
        )
        Image(
            modifier = Modifier
                .size(40.dp)
                .offset(y = 25.dp),
            painter = painterResource(R.drawable.pawn),
            contentDescription = stringResource(R.string.house_red)
        )
        Tower()
    }
}
