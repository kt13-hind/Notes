package com.example.notes

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class NoteViewModelFactory(
    val application: android.app.Application,
    val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val appDatabase = NotesDatabase.getDatabase(context)
        val repo = NotesRepo(appDatabase.noteDao())
        return NoteViewModel(application,repo) as T

    }

}