package com.example.duidtrack.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.duidtrack.data.database.entities.PlayerStateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerStateDao {
    @Query("SELECT * FROM player_state WHERE id = 0")
    fun getPlayerState(): Flow<PlayerStateEntity?>

    @Insert
    suspend fun insert(playerState: PlayerStateEntity)

    @Update
    suspend fun update(playerState: PlayerStateEntity)
}
