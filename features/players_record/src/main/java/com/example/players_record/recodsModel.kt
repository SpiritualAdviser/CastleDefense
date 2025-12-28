package com.example.players_record

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.ViewModel
import com.example.core.internet.ServerRepository
import com.example.core.roomData.PlayerEntity
import com.example.core.roomData.RoomDataRepository
import com.example.core.sound.SoundController
import com.example.navigation.NavDirection
import com.example.navigation.NavigationManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class RecordsModel @Inject constructor(
    private val soundController: SoundController,
    private val navigationManager: NavigationManager,
    private val navDirection: NavDirection,
    private val serverRepository: ServerRepository,
    private val roomDataRepository: RoomDataRepository

) : ViewModel() {
    private var allPlayers = mutableStateListOf<PlayerEntity>()
     var activePlayer: PlayerEntity = roomDataRepository.getActivePlayer()

    init {
        getAllPlayersFromServer()
    }

    fun soundMute() {
        soundController.soundMute()
    }

    fun goToHomeScreen() {
        navigationManager.navigate(navDirection.homeScreen)
    }

    fun getAllPlayers(): SnapshotStateList<PlayerEntity> {
        return allPlayers
    }

    private fun getAllPlayersFromServer() {
        allPlayers = serverRepository.getPlayers().toMutableStateList()
    }

    fun updatePlayers() {
        serverRepository.getData()
    }
}