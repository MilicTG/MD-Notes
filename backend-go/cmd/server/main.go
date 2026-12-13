package main

import (
	"log"
	"net/http"

	"md-notes-go/internal/db"
	"md-notes-go/internal/health"
	"md-notes-go/internal/notes"

	"md-notes-go/internal/images"
)

func main() {
	database, err := db.Open("data/notes.db")
	if err != nil {
		log.Fatalf("Failed to open database: %v", err)
	}
	defer database.Close()

	imageRepo, err := images.NewRepository(database, "data/uploads")
	if err != nil {
		log.Fatalf("Failed to create image repository: %v", err)
	}

	noteRepo := notes.NewRepository(database)
	noteHandler := notes.NewHandler(noteRepo)
	imageHandler := images.NewHandler(imageRepo)

	mux := http.NewServeMux()
	health.RegisterRoutes(mux)
	noteHandler.RegisterRoutes(mux)
	imageHandler.RegisterRoutes(mux)

	log.Println("Starting server on :8081")
	if err := http.ListenAndServe(":8081", mux); err != nil {
		log.Fatalf("Server failed to start: %v", err)
	}
}
