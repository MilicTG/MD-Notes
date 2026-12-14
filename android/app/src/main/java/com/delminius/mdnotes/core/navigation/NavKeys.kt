package com.delminius.mdnotes.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object NotesListKey : NavKey

@Serializable
data class NoteEditorKey(
    val noteId: String? = null,
): NavKey