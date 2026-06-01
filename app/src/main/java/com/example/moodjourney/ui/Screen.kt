package com.example.moodjourney.ui

import kotlinx.serialization.Serializable


sealed class Screen {
    object Home : Screen()
    object AddEdit : Screen() {

        const val ROUTE = "add_edit_screen?entryId={entryId}"
        fun createRoute(entryId: Int = -1) = "add_edit_screen?entryId=$entryId"
    }
    object Detail : Screen() {
        const val ROUTE = "detail_screen/{entryId}"
        fun createRoute(entryId: Int) = "detail_screen/$entryId"
    }
}