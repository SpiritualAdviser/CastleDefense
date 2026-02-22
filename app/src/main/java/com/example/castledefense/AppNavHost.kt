package com.example.castledefense

import android.util.Log
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.scaleOut
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.home_screen.mainMenu.MainMenu
import com.example.infogame.Info
import com.example.levels_game.mainView.LevelGame
import com.example.navigation.NavDirection
import com.example.players.PlayersScreen
import com.example.players_record.Records
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppNavHost @Inject constructor(

    private val navDirection: NavDirection
) {

    init {
        Log.d("my", "AppNavigation_init")
    }

    private lateinit var _navController: NavHostController

    @Composable
    fun CreateNavHost() {

        _navController = rememberNavController()

        NavHost(navController = _navController,
            startDestination = navDirection.homeScreen.destination,
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None })

        {
            composable(navDirection.homeScreen.destination) { MainMenu() }
            composable(navDirection.startGame.destination,
                exitTransition = {
                    scaleOut(
                        animationSpec = tween(300, easing = LinearEasing)
                    )
                }) { LevelGame()}
            composable(navDirection.players.destination) { PlayersScreen()}
            composable(navDirection.playersRecords.destination) {Records() }
            composable(navDirection.info.destination) {Info("https://spiritualadviser.github.io/Standcorexam/")}
        }
    }

    fun getNavController(): NavController {
        return _navController
    }
}



