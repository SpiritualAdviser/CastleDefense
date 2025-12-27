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
import com.example.navigation.NavDirection
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppNavHost @Inject constructor(

    val navDirection: NavDirection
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
            exitTransition = { ExitTransition.None }) {

            composable(navDirection.homeScreen.destination) { }
//            composable(
//                Routes.LevelGame.route,
////                enterTransition = {
////                    scaleIn(
////                        animationSpec = tween(300, easing = LinearEasing),
////                    )
////                },
//                exitTransition = {
//                    scaleOut(
//                        animationSpec = tween(300, easing = LinearEasing),
//                    )
//                }
//            ) { }
//            composable(Routes.Players.route) { }
//            composable(Routes.PlayersRecords.route) { }
//            composable(Routes.Info.route) {}
//        }
        }
    }
    fun getNavController(): NavController {
        return _navController
    }
}



