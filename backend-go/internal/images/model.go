package images

type Record struct {
	ID           string
	Filename     string
	OriginalName string
	MimeType     string
	SizeBytes    int64
	CreatedAt    string
}

type Response struct {
	ID        string `json:"id"`
	URL       string `json:"url"`
	MimeType  string `json:"mimeType"`
	SizeBytes int64  `json:"sizeBytes"`
	CreatedAt string `json:"createdAt"`
}

func (r Record) ToResponse() Response {
	return Response{
		ID:        r.ID,
		URL:       "/api/images/" + r.ID,
		MimeType:  r.MimeType,
		SizeBytes: r.SizeBytes,
		CreatedAt: r.CreatedAt,
	}
}
