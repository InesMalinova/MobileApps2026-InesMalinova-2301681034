package com.example.moodjourney.ui

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import com.example.moodjourney.data.MoodEntry

class MoodViewModel(application: Application) : AndroidViewModel(application) {
    val allEntries = mutableStateListOf<MoodEntry>()
    private var currentId = 1
    fun insert(entry: MoodEntry) {
        val entryWithId = entry.copy(id = currentId)
        allEntries.add(entryWithId)
        currentId++
    }
    fun update(updatedEntry: MoodEntry) {
        val index = allEntries.indexOfFirst { it.id == updatedEntry.id }
        if (index != -1) {
            allEntries[index] = updatedEntry
        }
    }
    fun delete(entry: MoodEntry) {
        allEntries.removeIf { it.id == entry.id }
    }
    fun getEntryById(entryId: Int, entries: List<MoodEntry>): MoodEntry? {
        return allEntries.find { it.id == entryId }
    }
}