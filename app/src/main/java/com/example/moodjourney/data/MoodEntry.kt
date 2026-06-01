package com.example.moodjourney.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mood_entries")
data class MoodEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val mood: String,
    val note: String,
    val dateTime: String,
    val imagePath: String?,
    val latitude: Double?,
    val longitude: Double?
)