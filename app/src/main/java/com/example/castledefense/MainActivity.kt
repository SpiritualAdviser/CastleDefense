package com.example.castledefense

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import com.example.castledefense.ui.theme.CastleDefenseTheme
import com.example.navigation.NavigationManager
import com.example.core.sound.SoundController
import com.example.game_engine.core.animation.SpriteAnimation
import com.example.game_engine.helper.ScreenSize
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var spriteAnimation: SpriteAnimation

    @Inject
    lateinit var soundController: SoundController

    @Inject
    lateinit var appNavHost: AppNavHost

    @Inject
    lateinit var navigationManager: NavigationManager

    @Inject
    lateinit var screenSize: ScreenSize

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            screenSize.GetScreenSize()

            spriteAnimation.setAnimationOnGame()

            if (!soundController.isRun) {
                soundController.createMediaPlayer()
                soundController.playMainTheme()
            }

            CastleDefenseTheme {

                appNavHost.CreateNavHost()

                navigationManager.commands.collectAsState().value.also { command ->
                    if (command.destination.isNotEmpty()) {
                        appNavHost.getNavController().navigate(command.destination){
                            popUpTo(command.destination)
                            launchSingleTop = true
                        }
                    }
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) {
            soundController.soundMuteOnStop()
        }
    }

    override fun onRestart() {
        super.onRestart()
        if (soundController.isRun) {
            soundController.soundMuteOnRestart()
        }
    }
}