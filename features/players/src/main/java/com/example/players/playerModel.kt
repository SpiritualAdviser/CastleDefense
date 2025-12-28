package com.example.players

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.roomData.PlayerEntity
import com.example.core.roomData.RoomDataRepository
import com.example.core.sound.SoundController
import com.example.navigation.NavDirection
import com.example.navigation.NavigationManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerModel @Inject constructor(
    private val soundController: SoundController,
    private val navigationManager: NavigationManager,
    private val navDirection: NavDirection,
    private val roomDataRepository: RoomDataRepository
) : ViewModel() {
    var allPlayers = mutableStateOf(listOf<PlayerEntity>())
    var nameNewPlayer = mutableStateOf("")
    var nameNoEmpty = false

    init {
        startRoomData()
    }

    fun soundMute() {
        soundController.soundMute()
    }

    fun setNameOnAddPlayer(name: String) {
        nameNewPlayer.value = name
    }

    fun goToHomeScreen() {
        navigationManager.navigate(navDirection.homeScreen)
    }

    fun setActivePlayerOnGame(player: PlayerEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            resetPlayers()
            player.isActive = true
            update(player)
        }
    }

    private fun resetPlayers() {
        roomDataRepository.setInactiveAllPlayers()
    }

    private fun update(player: PlayerEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            roomDataRepository.updateAllPlayer(player)
        }
    }

    fun deletePlayer(player: PlayerEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            roomDataRepository.delete(player)
        }
    }

    fun addPlayer() {
        if (nameNewPlayer.value.isNotEmpty()) {
            nameNoEmpty = true

            viewModelScope.launch(Dispatchers.IO) {
                roomDataRepository.setInactiveAllPlayers()
                roomDataRepository.createPlayer(nameNewPlayer.value)
                nameNewPlayer.value = ""
                nameNoEmpty = false
            }
        }
    }

    private fun startRoomData() {
        viewModelScope.launch(Dispatchers.IO) {
            roomDataRepository.getRoomDataBase().collect { players ->
                allPlayers.value = players.toList()
            }
        }
    }
}