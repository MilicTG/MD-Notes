package main

import (
	"log"
	"net/http"

	"md-notes-go/internal/health"
)

func main() {
	mux := http.NewServeMux()
	health.RegisterRoutes(mux)

	log.Println("Starting server on :8081")
	if err := http.ListenAndServe(":8081", mux); err != nil {
		log.Fatalf("Server failed to start: %v", err)
	}
}
