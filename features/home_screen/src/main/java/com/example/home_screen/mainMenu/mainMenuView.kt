package com.example.home_screen.mainMenu


import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.core.gameConfig.GameConfig
import com.example.home_screen.R
import com.example.home_screen.mainMenu.theme.water

@Composable
fun MainMenu() {
    WaterBackground()
    AnimatedVisibility(
        visible = GameConfig.showAnimateOnStartGame.value,
        enter = fadeIn(tween(2000)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = ((-29).dp)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Logo()
            Spacer(Modifier.height(15.dp))
            ButtonMenu()
        }
    }
    ButtonNaviBar()
}

@Composable
fun Logo() {
    Image(
        painter = painterResource(R.drawable.logo), contentDescription = "main bg",
    )
}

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

@Composable
fun AnimatedVisibilityScope.ButtonMenu(mainMenuModel: MenuModel = hiltViewModel()) {
    Column(
        modifier = Modifier.animateEnterExit(
            expandVertically(
                tween(2000, delayMillis = 1000),
                expandFrom = Alignment.Bottom
            )
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center


    ) {
        IconButton(
            onClick = { mainMenuModel.startGame() },
            modifier = Modifier
                .width(120.dp)
                .paint(
                    painter = painterResource(R.drawable.red),
                    contentScale = ContentScale.FillWidth
                )
        ) {
            Text(
                modifier = Modifier.offset(y = (-2).dp),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                text = "START",
            )
        }

        IconButton(
            onClick = { mainMenuModel.goToPlayers() },
            modifier = Modifier
                .width(120.dp)
                .paint(
                    painter = painterResource(R.drawable.blue),
                    contentScale = ContentScale.FillWidth
                )
        ) {
            Text(
                modifier = Modifier.offset(y = (-2).dp),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                text = "PLAYERS",
            )
        }

        IconButton(
            onClick = { mainMenuModel.goToPlayersRecords() },
            modifier = Modifier
                .width(120.dp)
                .paint(
                    painter = painterResource(R.drawable.blue),
                    contentScale = ContentScale.FillWidth
                )
        ) {
            Text(
                modifier = Modifier.offset(y = (-2).dp),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                text = "RECORDS",
            )
        }

        IconButton(
            onClick = { mainMenuModel.goToInfo() },
            modifier = Modifier
                .width(120.dp)
                .paint(
                    painter = painterResource(R.drawable.yellow),
                    contentScale = ContentScale.FillWidth
                )
        ) {
            Text(
                modifier = Modifier.offset(y = (-2).dp),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                text = "INFO",
            )
        }
    }
}
