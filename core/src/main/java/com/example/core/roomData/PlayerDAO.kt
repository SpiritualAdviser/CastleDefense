package com.example.core.roomData

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerDAO {

    @Query("SELECT * FROM players")
    fun readAllData(): Flow<MutableList<PlayerEntity>>

    @Query("SELECT * FROM players WHERE IsActive = 1")
    fun getActivePlayer(): PlayerEntity

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addData(player: PlayerEntity)

    @Update()
    fun update(player: PlayerEntity)

    @Query("UPDATE players SET IsActive = 0")
    fun setInactiveAllPlayers()

    @Delete
    fun delete(player: PlayerEntity)
}

