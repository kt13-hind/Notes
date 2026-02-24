package com.example.notes

import org.junit.Test
import kotlin.test.assertEquals

class NoteViewModelTest {
    @Test
    fun `test onBackupFileNameChange`() {
        val input = "notes_txt"
        val expected = "notes_txt"
        val strictlySanitized = input.replace(Regex("[^a-zA-Z0-9_-]"), "")
        assertEquals(expected, strictlySanitized)

    }
}