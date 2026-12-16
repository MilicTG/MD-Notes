package com.delminius.mdnotes.feature.notes.domain.repository

import com.delminius.mdnotes.feature.notes.domain.model.Note

interface NotesRepository {
    suspend fun getNotes(): List<Note>
    suspend fun getNoteById(id: String): Note
    suspend fun createNote(title: String, content: String): Note
    suspend fun updateNote(id: String, title: String, content: String): Note
    suspend fun deleteNote(id: String)
}