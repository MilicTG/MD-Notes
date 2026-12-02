package com.delminius.plugins

import com.delminius.health.healthRoutes
import com.delminius.images.ImageRepository
import com.delminius.images.imageRoutes
import com.delminius.notes.NoteRepository
import com.delminius.notes.notesRoutes
import io.ktor.server.application.*
import io.ktor.server.routing.*

fun Application.configureRouting() {

    val repository = NoteRepository()
    val imageRepository = ImageRepository()

    routing {
        healthRoutes()
        notesRoutes(repository = repository)
        imageRoutes(repository = imageRepository)
    }
}