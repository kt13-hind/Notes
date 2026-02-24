package com.example.notes

import kotlinx.coroutines.flow.Flow

class NotesRepo(private val noteDao: NoteDao) {
    fun getAllNotes(): Flow<List<Note>> {
        return noteDao.getAll()
    }

    fun getAllNotesList() : List<Note> {
        return noteDao.getAllNotesList()
    }

    suspend fun insert(note: Note) {
        noteDao.insertAll(note)
    }

    suspend fun update(id: Int, heading: String, content: String) {
        noteDao.updateNote(Note(
            id = id,
            heading = heading,
            content = content
        ))
    }

    suspend fun delete(note: Note) {
        noteDao.delete(note)
    }

}