package com.example.core.roomData

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "players")
class PlayerEntity(
    @PrimaryKey() var id: String = UUID.randomUUID().toString(),
    var playerName: String,
    var achievements: Int = 0,
    var isActive: Boolean = true,
)
