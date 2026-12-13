package images

import (
	"database/sql"
	"errors"
	"os"
	"path/filepath"
	"time"

	"github.com/google/uuid"
)

var ErrNotFound = errors.New("image not found")

type Repository struct {
	db        *sql.DB
	uploadDir string
}

func NewRepository(db *sql.DB, uploadDir string) (*Repository, error) {
	if err := os.MkdirAll(uploadDir, 0o755); err != nil {
		return nil, err
	}
	return &Repository{db: db, uploadDir: uploadDir}, nil
}

func (r *Repository) Save(originalName, mimeType, ext string, data []byte) (Record, error) {
	id := uuid.NewString()
	filename := id + "." + ext
	now := time.Now().UTC().Format(time.RFC3339)

	fullPath := filepath.Join(r.uploadDir, filename)
	if err := os.WriteFile(fullPath, data, 0o644); err != nil {
		return Record{}, err
	}

	rec := Record{
		ID:           id,
		Filename:     filename,
		OriginalName: originalName,
		MimeType:     mimeType,
		SizeBytes:    int64(len(data)),
		CreatedAt:    now,
	}

	_, err := r.db.Exec(
		`INSERT INTO images (id, filename, original_name, mime_type, size_bytes, created_at)
		 VALUES (?, ?, ?, ?, ?, ?)`,
		rec.ID, rec.Filename, rec.OriginalName, rec.MimeType, rec.SizeBytes, rec.CreatedAt,
	)
	if err != nil {
		_ = os.Remove(fullPath)
		return Record{}, err
	}

	return rec, nil
}

func (r *Repository) FindByID(id string) (Record, error) {
	var rec Record
	err := r.db.QueryRow(
		`SELECT id, filename, original_name, mime_type, size_bytes, created_at
		 FROM images WHERE id = ?`,
		id,
	).Scan(&rec.ID, &rec.Filename, &rec.OriginalName, &rec.MimeType, &rec.SizeBytes, &rec.CreatedAt)

	if errors.Is(err, sql.ErrNoRows) {
		return Record{}, ErrNotFound
	}
	if err != nil {
		return Record{}, err
	}

	return rec, nil
}

func (r *Repository) ReadFile(rec Record) ([]byte, error) {
	data, err := os.ReadFile(filepath.Join(r.uploadDir, rec.Filename))
	if errors.Is(err, os.ErrNotExist) {
		return nil, ErrNotFound
	}
	return data, err
}

func (r *Repository) Delete(id string) error {
	rec, err := r.FindByID(id)
	if err != nil {
		return err
	}

	_ = os.Remove(filepath.Join(r.uploadDir, rec.Filename))

	res, err := r.db.Exec(`DELETE FROM images WHERE id = ?`, id)
	if err != nil {
		return err
	}

	affected, err := res.RowsAffected()
	if err != nil {
		return err
	}
	if affected == 0 {
		return ErrNotFound
	}

	return nil
}
