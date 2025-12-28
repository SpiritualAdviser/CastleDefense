package com.example.core.internet

import com.example.core.roomData.PlayerEntity
import kotlinx.serialization.Serializable


@Serializable
data class PlayersDataServer(
    var players: MutableList<PlayerEntity>
)