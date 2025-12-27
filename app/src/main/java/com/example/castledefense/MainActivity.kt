package com.example.castledefense

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.castledefense.ui.theme.CastleDefenseTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CastleDefenseTheme {
//                val navController = rememberNavController()
//
//                navigationManager.commands.collectAsState().value.also { command ->
//                    if (command.destination.isNotEmpty()) {
//                        navController.navigate(command.destination)
//                    }
//                }
            }
        }
    }
}