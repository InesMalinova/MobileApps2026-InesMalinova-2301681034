package com.example.moodjourney.data

import android.content.Context


class MoodDatabase {
    companion object {
        fun getDatabase(context: Context): MoodDao {
            return MoodDao()
        }
    }
}