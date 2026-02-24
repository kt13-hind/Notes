package com.example.notes

import android.app.Application
import android.content.ContentValues
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVPrinter
import java.io.OutputStreamWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NoteViewModel(application: Application, val notesRepo: NotesRepo) :
    AndroidViewModel(application) {
    val TAG = "NoteViewModel"

    var heading by mutableStateOf("")
        private set // publicly readable but writable only in the instance

    var content by mutableStateOf("")
        private set

    var deleteNote by mutableStateOf<Note?>(null)
        private set

    fun onDetetNote(note: Note?) {
        deleteNote = note
    }

    fun onHeadingChange(newHeading: String) {
        heading = newHeading
    }

    fun onContentChange(newContent: String) {
        content = newContent
    }

    fun getAllNotes(): Flow<List<Note>> {
        return notesRepo.getAllNotes()
    }

    var dropDownExpanded by mutableStateOf(false)
        private set

    fun isDropDownExpanded(value: Boolean) {
        dropDownExpanded = value
    }

    fun updateNote(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val updatedRow = notesRepo.update(id, heading, content)
                Log.d(TAG, "Updated rows: $updatedRow")
                heading = ""
                content = ""
            } catch (exception: Exception) {
                Log.d(TAG, "" + exception.message)
            }
        }

    }

    fun createANote() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                if (heading.isBlank() && content.isBlank()) {
                    Log.d(TAG, "The note is blank do nothing")
                } else {
                    Log.d(TAG, "create")
                    notesRepo.insert(Note(heading = heading, content = content))
                    heading = ""
                    content = ""
                }

            } catch (exception: Exception) {
                Log.d(TAG, "" + exception.message)
            }
        }
    }

    fun deleteNote(note: Note = deleteNote!!) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                notesRepo.delete(note)
                onDetetNote(null)
            } catch (exception: Exception) {
                Log.d(TAG, "" + exception.message)
            }
        }
    }

    fun onExport(way: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val status = onExportInternal(way)
            withContext(Dispatchers.Main) {
                if (status)
                Toast.makeText(getApplication(),
                    "Notes are backed up in Downloads!",
                    Toast.LENGTH_SHORT).show()
                else
                    Toast.makeText(getApplication(),
                        "Export failed! No notes to export or an error occurred.",
                        Toast.LENGTH_SHORT).show()
            }
        }
    }
    // function is suspended because the database repo method can be called only from a suspended function or a coroutine scope,
    // and this function is called from a coroutine scope (viewModelScope.launch)
    private suspend fun onExportInternal(way: String): Boolean {
        Log.d(TAG, "$way")
        val notes = notesRepo.getAllNotesList()
        if (notes.isEmpty()) {
            Log.d(TAG, "No notes to export")
            return false
        }
        var filename = "notes"
        var mimeType = ""
        val dateFormatter = SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault())
        when (way) {
            ExportTypes.csv -> {
                mimeType = "text/csv"
                filename = "$filename.csv"
            }

            ExportTypes.txt -> {
                mimeType = "text/plain"
                filename = "$filename.txt"
            }
        }
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
            put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        }
        val uri = getApplication<Application>().contentResolver.insert(
            MediaStore.Downloads.EXTERNAL_CONTENT_URI,
            values
        )
        try {
            getApplication<Application>().contentResolver.openOutputStream(uri!!)
                .use { outputStream ->
                    if (way == ExportTypes.csv) {
                        val writer = OutputStreamWriter(outputStream, "UTF-8")
                        val csvPrinter = CSVPrinter(writer, CSVFormat.EXCEL)
                        notes.forEach { note ->
                            csvPrinter.printRecord(note.heading, note.content,
                                dateFormatter.format(Date(note.createdAt))
                            )
                        }
                        csvPrinter.flush()
                        csvPrinter.close()
                        return true
                    } else {
                        val contentToSave = buildString {
                            notes.forEach {
                                append("------ Heading: ${it.heading}------\n")
                                append("Content: ${it.content}\n")
                                append("------ Date Modified/Created: ${dateFormatter.format(Date(it.createdAt))}------\n\n")
                            }
                        }
                        outputStream?.write(contentToSave.toByteArray())
                        return true
                    }

                }

        } catch (e: Exception) {
            Log.e(TAG, "Export failed", e)
            return false
        }


    }


}

object ExportTypes {
    val csv = "Export CSV"
    val txt = "Export TXT"
}