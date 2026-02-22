package com.example.core.internet

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.example.core.roomData.PlayerEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ServerRepository @Inject constructor(
    @ApplicationContext val context: Context,
    private val retrofitClient: RetrofitClient
) {
    init {
        Log.d("my", "PlayersRecordsRepository")
    }

    private var haveDataFromServer = false
    private var activePlayer: PlayerEntity? = null
    private var playersDataServer = PlayersDataServer(players = mutableListOf())

    fun updateActivePlayer(playerEntity: PlayerEntity) {
        activePlayer = playerEntity
    }

    fun getPlayers(): MutableList<PlayerEntity> {
        return playersDataServer.players
    }

    fun getData() {
        if (!isOnline(context)) {
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val result = retrofitClient.apiService.getData()
                if (result.isSuccessful) {
                    result.body()?.let {
                        playersDataServer = it
                        haveDataFromServer = true
                    }
                    Log.d("my", "result.isSuccessful")
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun postData(player: PlayerEntity) {
        if (!isOnline(context) || !haveDataFromServer) {
            return
        }
        updatePlayersData(player)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                retrofitClient.apiService.postData(
                    dataModal = playersDataServer
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun updatePlayersData(player: PlayerEntity) {
        val isPlayerInBase = playersDataServer.players.find { player.id == it.id }

        if (isPlayerInBase != null) {
            isPlayerInBase.achievements = player.achievements
        } else {
            playersDataServer.players.add(player)
        }
    }
}

private fun isOnline(context: Context): Boolean {
    val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val capabilities =
        connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork)
    if (capabilities != null) {
        if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
            Log.i("Internet", "NetworkCapabilities.TRANSPORT_CELLULAR")
            return true
        } else if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
            Log.i("Internet", "NetworkCapabilities.TRANSPORT_WIFI")
            return true
        } else if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) {
            Log.i("Internet", "NetworkCapabilities.TRANSPORT_ETHERNET")
            return true
        }
    }
    return false
}
