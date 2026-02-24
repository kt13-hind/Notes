package com.example.notes

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity("notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo ("created_at") val createdAt: Long = System.currentTimeMillis(),
    var heading: String,
    var content: String,
)
