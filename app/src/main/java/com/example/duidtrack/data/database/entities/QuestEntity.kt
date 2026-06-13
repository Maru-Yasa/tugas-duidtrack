package com.example.duidtrack.data.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quests")
data class QuestEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: Long,
    val type: String,
    val target: Int,
    val progress: Int = 0,
    val completed: Boolean = false
)
