package com.example.moodjourney.data


class MoodDao {

    private val moodList = mutableListOf<MoodEntry>()

    fun insert(entry: MoodEntry) {
        moodList.add(entry)
    }

    fun getAllMoods(): List<MoodEntry> {
        return moodList
    }
}