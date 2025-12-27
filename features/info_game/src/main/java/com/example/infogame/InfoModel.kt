package com.example.infogame

import androidx.lifecycle.ViewModel
import com.example.navigation.NavDirection
import com.example.navigation.NavigationManager
import com.example.towerdefense.core.sound.SoundController

import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class InfoModel @Inject constructor(

    private val navigationManager: NavigationManager,
    private val navDirection: NavDirection,
    private val soundController: SoundController

) : ViewModel() {

    fun goToHomeScreen() {
        soundController.onWebView = false
        navigationManager.navigate(navDirection.homeScreen)
        soundController.playMainTheme()
    }

    fun soundMute() {
        soundController.soundMute()
    }
}