package health

import (
	"net/http"

	"md-notes-go/internal/httpx"
)

type Response struct {
	Status  string `json:"status"`
	Service string `json:"service"`
}

func RegisterRoutes(mux *http.ServeMux) {
	mux.HandleFunc("GET /health", handleHealth)
}

func handleHealth(w http.ResponseWriter, r *http.Request) {
	httpx.WriteJSON(w, http.StatusOK, Response{
		Status:  "ok",
		Service: "md-notes-go",
	})
}
