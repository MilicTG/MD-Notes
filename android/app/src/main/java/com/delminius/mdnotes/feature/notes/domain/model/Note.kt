package com.delminius.mdnotes.feature.notes.domain.model

data class Note(
    val id: String,
    val title: String,
    val content: String,
    val createdAt: String,
    val updatedAt: String,
)
