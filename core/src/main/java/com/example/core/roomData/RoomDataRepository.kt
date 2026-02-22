package com.example.core.roomData

import android.content.Context
import android.util.Log
import com.example.core.internet.ServerRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomDataRepository @Inject constructor(
    @ApplicationContext
    private val context: Context,
    private val playerRepository: ServerRepository
) {
    private var useServer = false
    private var roomDatabase: PlayerDatabase = getPlayerDatabase(context)
    private var activePlayer: PlayerEntity = PlayerEntity(
        playerName = "Player"
    )
    private var allPlayers: MutableList<PlayerEntity> = mutableListOf()

    private fun getPlayerDatabase(context: Context): PlayerDatabase {
        return PlayerDatabase.getDatabase(context)
    }

    fun getRoomDataBase(): Flow<MutableList<PlayerEntity>> {
        return roomDatabase.getDao().readAllData()
    }

    fun getAllPlayers(): MutableList<PlayerEntity> {
        return allPlayers
    }

    fun startRoomData(useInternetServer: Boolean = false) {
        val bataBase = roomDatabase.getDao().readAllData()
        useServer = useInternetServer
        CoroutineScope(Dispatchers.IO).launch {

            bataBase.collectLatest { players ->
                if (players.isEmpty()) {
                    createPlayer("Player")
                }
                Log.d("my", "on allPlayers.collectLatest${players.size}")
                activePlayer = roomDatabase.getDao().getActivePlayer()
            }
        }
    }

    suspend fun createPlayer(name: String) {
        val newPlayer = PlayerEntity(
            playerName = name,
            isActive = true
        )
        addPlayer(newPlayer)
    }

    fun getActivePlayer(): PlayerEntity {
        return activePlayer
    }

    private suspend fun addPlayer(player: PlayerEntity) {
        roomDatabase.getDao().addData(player)
    }

    fun updateScore(score: Int) {
        activePlayer.achievements = score
        roomDatabase.getDao().update(activePlayer)

        if (useServer) {
            playerRepository.updateActivePlayer(activePlayer)
            playerRepository.postData(activePlayer)
        }
    }

    fun updateAllPlayer(player: PlayerEntity) {
        activePlayer = player
        roomDatabase.getDao().update(activePlayer)
    }

    fun setInactiveAllPlayers() {
        roomDatabase.getDao().setInactiveAllPlayers()
    }

    fun delete(player: PlayerEntity) {
        roomDatabase.getDao().delete(player)
    }
}