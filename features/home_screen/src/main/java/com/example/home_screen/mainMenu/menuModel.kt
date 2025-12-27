package com.example.home_screen.mainMenu

import androidx.lifecycle.ViewModel
import com.example.core.gameConfig.GameConfig
import com.example.navigation.NavDirection
import com.example.navigation.NavigationManager
import com.example.towerdefense.core.sound.SoundController
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MenuModel @Inject constructor(
    private val navigationManager: NavigationManager,
    private val navDirection: NavDirection,
    private val soundController: SoundController

) : ViewModel() {
    init {
        GameConfig.showAnimateOnStartGame.value = true
    }

    fun startGame() {
        navigationManager.navigate(navDirection.startGame)
        soundController.clickUi()
        soundController.playLevelTheme()
    }

    fun goToPlayers() {
        navigationManager.navigate(navDirection.players)
        soundController.clickUi()
    }

    fun goToPlayersRecords() {
        navigationManager.navigate(navDirection.playersRecords)
        soundController.clickUi()
    }

    fun goToInfo() {
        soundController.onWebView = true
        soundController.soundMuteOnStop()
        navigationManager.navigate(navDirection.info)
        soundController.clickUi()
    }

    fun soundMute() {
        soundController.soundMute()
    }
}