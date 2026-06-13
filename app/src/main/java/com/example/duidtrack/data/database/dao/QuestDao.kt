package com.example.duidtrack.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.duidtrack.data.database.entities.QuestEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestDao {
    @Query("SELECT * FROM quests WHERE date = :date ORDER BY type")
    fun getQuestsForDate(date: Long): Flow<List<QuestEntity>>

    @Query("SELECT * FROM quests WHERE date = :date AND completed = 0")
    suspend fun getIncompleteQuestsForDate(date: Long): List<QuestEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(quest: QuestEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(quests: List<QuestEntity>)

    @Update
    suspend fun update(quest: QuestEntity)

    @Query("DELETE FROM quests WHERE date < :date")
    suspend fun deleteOldQuests(date: Long)
}
