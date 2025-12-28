package com.example.core.roomData

import androidx.room.TypeConverter
import com.google.gson.Gson

class ConverterTypes {
    @TypeConverter
    fun fromPlayersToJSON(players: Players): String {
        return Gson().toJson(players)
    }

    @TypeConverter
    fun fromJSONToPlayers(json: String): Players {
        return Gson().fromJson(json, Players::class.java)
    }
}