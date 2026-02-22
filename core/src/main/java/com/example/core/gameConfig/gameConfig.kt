package com.example.core.gameConfig

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object GameConfig {

    val GAME_VERSION = "a-1.0"
    const val CHEAT = false

    private const val MAX_ENEMY = 1
    const val MAX_TARGETS = 1
    const val MAX_BARRIER = 5
    const val MAX_ENEMY_ON_TARGET = 1

    var SOUND_MUTED by mutableStateOf(false)

    var showAnimateOnStartGame = mutableStateOf(false)

    const val INIT_DISTANCE_BETWEEN = 50000F
    const val LENGTH_STEP_ENEMY = 5F
    const val LENGTH_LOOK_AHEAD =50F
    const val TIME_DO_STEP_ENEMY = 15L
    const val EXPERIMENTAL_FUN = false
    var currentNumberEnemy = MAX_ENEMY
    var experimentalCore = EXPERIMENTAL_FUN
    var gameOver= false
}