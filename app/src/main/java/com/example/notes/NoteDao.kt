package com.example.notes

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes")
    fun getAll() : Flow<List<Note>>

    @Query("SELECT * FROM notes")
    fun getAllNotesList() : List<Note>

    @Query("SELECT * FROM notes WHERE heading LIKE '%' || :heading || '%'")
    fun loadAllByHeading(heading: String) : List<Note>

    @Query("SELECT * FROM notes WHERE id IS :id")
    fun findById(id: Int) : Note

    @Insert
    fun insertAll(vararg notes: Note)

    @Update
    fun updateNote(note: Note) : Int

    @Delete
    fun delete(note: Note)

}