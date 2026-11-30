```mermaid
sequenceDiagram
    participant C as Client (browser/app)
    participant A as API server
    participant S3 as S3 bucket
    participant DB as Database

    C->>A: Request presigned PUT URL<br/>(authenticated: user 123)
    A->>A: Generate key users/123/{uuid}.jpg
    A->>S3: Create presigned PUT URL (TTL ~5 min)
    A-->>C: 200 OK + { presignedUrl, key }

    C->>S3: PUT profile photo bytes to presignedUrl
    S3-->>C: 200 OK

    C->>A: "Set profile pic" (confirm upload)
    A->>S3: HEAD object (verify it exists & size/type ok)
    alt Object missing or invalid
        A-->>C: 409 Conflict / error
    else Object valid
        A->>DB: UPDATE users SET profile_photo_key = key
        A-->>C: 200 OK + storage URL
    end

    C->>C: Display photo via storage URL<br/>(public bucket URL, CDN, or presigned GET)```