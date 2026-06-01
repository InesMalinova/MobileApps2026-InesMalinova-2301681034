package com.example.moodjourney

import android.app.Application
import com.example.moodjourney.data.MoodEntry
import com.example.moodjourney.ui.MoodViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun test_insert_and_delete_mood_entry() {
        val viewModel = MoodViewModel(Application())

        assertTrue(viewModel.allEntries.isEmpty())

        val testEntry = MoodEntry(
            id = 0,
            mood = "😊",
            note = "Тестов запис",
            dateTime = "28.05.2026 12:00",
            imagePath = null,
            latitude = null,
            longitude = null
        )
        viewModel.insert(testEntry)

        assertEquals(1, viewModel.allEntries.size)
        assertEquals("😊", viewModel.allEntries[0].mood)
        assertEquals("Тестов запис", viewModel.allEntries[0].note)

        viewModel.delete(viewModel.allEntries[0])

        assertTrue(viewModel.allEntries.isEmpty())
    }
}