package com.example.levels_game.mainView

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.levels_game.models.LevelModel
import com.example.levels_game.supportView.GameInfo
import com.example.levels_game.supportView.LevelNaviBar

@Composable
fun LevelGame(levelModel: LevelModel = hiltViewModel()) {
    BackHandler {
        levelModel.goToHomeScreen()
    }
    Background()
    GameOverlay()
    GameInfo()
    LevelNaviBar(levelModel)
}