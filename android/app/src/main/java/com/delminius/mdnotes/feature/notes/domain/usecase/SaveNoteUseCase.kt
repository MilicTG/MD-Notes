package com.delminius.mdnotes.feature.notes.domain.usecase

import com.delminius.mdnotes.feature.notes.domain.model.Note
import com.delminius.mdnotes.feature.notes.domain.repository.NotesRepository

class SaveNoteUseCase(
    private val repository: NotesRepository
) {
    suspend operator fun invoke(
        noteId: String?,
        title: String,
        content: String
    ): Result<Note> {
        val trimmedTitle = title.trim()

        if (trimmedTitle.isEmpty() || trimmedTitle.length > 200) {
            return Result.failure(IllegalArgumentException("Naslov mora imati između 1 i 200 znakova"))
        }

        if (content.length > 100_000) {
            return Result.failure(IllegalArgumentException("Sadržaj ne smije premašiti 100 000 znakova"))
        }

        return runCatching {
            if (noteId == null) {
                repository.createNote(title = trimmedTitle, content = content)
            } else {
                repository.updateNote(id = noteId, title = title, content = content)
            }
        }
    }
}