package notes

import (
	"encoding/json"
	"errors"
	"net/http"
	"strings"
	"unicode/utf8"

	"md-notes-go/internal/httpx"
)

type Handler struct {
	repo *Repository
}

func NewHandler(repo *Repository) *Handler {
	return &Handler{repo: repo}
}

func (h *Handler) RegisterRoutes(mux *http.ServeMux) {
	mux.HandleFunc("GET /api/notes", h.list)
	mux.HandleFunc("GET /api/notes/{id}", h.getByID)
	mux.HandleFunc("POST /api/notes", h.create)
	mux.HandleFunc("PUT /api/notes/{id}", h.update)
	mux.HandleFunc("DELETE /api/notes/{id}", h.delete)
}

func (h *Handler) list(w http.ResponseWriter, r *http.Request) {
	notes, err := h.repo.FindAll()
	if err != nil {
		httpx.WriteError(w, http.StatusInternalServerError, "INTERNAL_ERROR", "Failed to list notes")
		return
	}
	httpx.WriteJSON(w, http.StatusOK, notes)
}

func (h *Handler) getByID(w http.ResponseWriter, r *http.Request) {
	id := r.PathValue("id")

	note, err := h.repo.FindByID(id)
	if errors.Is(err, ErrNotFound) {
		httpx.WriteError(w, http.StatusNotFound, "NOT_FOUND", "Note not found")
		return
	}
	if err != nil {
		httpx.WriteError(w, http.StatusInternalServerError, "INTERNAL_ERROR", "Failed to load note")
		return
	}

	httpx.WriteJSON(w, http.StatusOK, note)
}

func (h *Handler) create(w http.ResponseWriter, r *http.Request) {
	var req CreateRequest
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		httpx.WriteError(w, http.StatusBadRequest, "VALIDATION_ERROR", "Invalid request body")
		return
	}

	req.Title = strings.TrimSpace(req.Title)
	if msg := validateNote(req.Title, req.Content); msg != "" {
		httpx.WriteError(w, http.StatusBadRequest, "VALIDATION_ERROR", msg)
		return
	}

	created, err := h.repo.Create(req)
	if err != nil {
		httpx.WriteError(w, http.StatusInternalServerError, "INTERNAL_ERROR", "Failed to create note")
		return
	}

	httpx.WriteJSON(w, http.StatusCreated, created)
}

func (h *Handler) update(w http.ResponseWriter, r *http.Request) {
	id := r.PathValue("id")

	var req UpdateRequest
	if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
		httpx.WriteError(w, http.StatusBadRequest, "VALIDATION_ERROR", "Invalid request body")
		return
	}

	req.Title = strings.TrimSpace(req.Title)
	if msg := validateNote(req.Title, req.Content); msg != "" {
		httpx.WriteError(w, http.StatusBadRequest, "VALIDATION_ERROR", msg)
		return
	}

	updated, err := h.repo.Update(id, req)
	if errors.Is(err, ErrNotFound) {
		httpx.WriteError(w, http.StatusNotFound, "NOT_FOUND", "Note not found")
		return
	}
	if err != nil {
		httpx.WriteError(w, http.StatusInternalServerError, "INTERNAL_ERROR", "Failed to update note")
		return
	}

	httpx.WriteJSON(w, http.StatusOK, updated)
}

func (h *Handler) delete(w http.ResponseWriter, r *http.Request) {
	id := r.PathValue("id")

	err := h.repo.Delete(id)
	if errors.Is(err, ErrNotFound) {
		httpx.WriteError(w, http.StatusNotFound, "NOT_FOUND", "Note not found")
		return
	}
	if err != nil {
		httpx.WriteError(w, http.StatusInternalServerError, "INTERNAL_ERROR", "Failed to delete note")
		return
	}

	w.WriteHeader(http.StatusNoContent)
}

func validateNote(title string, content string) string {
	titleLen := utf8.RuneCountInString(title)
	if titleLen == 0 || titleLen > 200 {
		return "Title must be between 1 and 200 characters"
	}
	if utf8.RuneCountInString(content) > 100_000 {
		return "Content exceeds maximum length of 100000 characters"
	}
	return ""
}
