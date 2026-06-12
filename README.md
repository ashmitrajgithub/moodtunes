# 🎵 MoodTunes — Journal-to-Playlist Generator

Write a journal entry; MoodTunes analyzes its sentiment, detects your **mood**, and
generates a matching **Spotify playlist**.

- **Frontend:** Next.js 14 (App Router, TypeScript)
- **Backend:** Spring Boot 3 (Java 17)
- **Sentiment:** dependency-free, lexicon-based analyzer on a valence/energy plane
- **Music:** Spotify Web API (Client Credentials flow) with a curated offline fallback

```
music/
├── backend/    # Spring Boot REST API  (port 8080)
└── frontend/   # Next.js web app       (port 3000)
```

---

## How it works

1. The frontend POSTs your journal text to `POST /api/analyze`.
2. The backend scores the text for **valence** (negative ↔ positive) and **energy**
   (calm ↔ intense), with simple negation/intensifier handling, then maps the point
   on that plane to one of 10 moods (Joyful, Calm, Sad, Anxious, Angry, Romantic, …).
3. The mood is turned into a Spotify search query; matching tracks are returned.
4. If Spotify credentials aren't configured, a hand-curated playlist for that mood is
   returned instead — so the app works end-to-end out of the box.

---

## Prerequisites

| Tool | Version | Notes |
|------|---------|-------|
| Node.js | 18+ | for the frontend |
| JDK | 17+ | for the backend (Temurin/OpenJDK recommended) |

Maven is **not** required — the backend ships with the Maven Wrapper (`./mvnw`).

On macOS you can install a JDK with Homebrew:

```bash
brew install temurin@17
```

---

## 1. Run the backend

```bash
cd backend
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

The API starts on **http://localhost:8080**. Verify it:

```bash
curl http://localhost:8080/api/health
# {"status":"ok","spotifyConfigured":false}
```

### (Optional) Enable live Spotify results

1. Create an app at the [Spotify Developer Dashboard](https://developer.spotify.com/dashboard).
2. Copy the **Client ID** and **Client Secret**.
3. Export them before starting the backend:

```bash
export SPOTIFY_CLIENT_ID=your_client_id
export SPOTIFY_CLIENT_SECRET=your_client_secret
./mvnw spring-boot:run
```

Without these, `spotifyConfigured` is `false` and the curated fallback is used.

> **Note:** the Client Credentials flow gives app-level access to search Spotify's
> public catalog. It does **not** require a user login and cannot create playlists in
> a user's account — MoodTunes surfaces tracks and deep-links to them on Spotify.

---

## 2. Run the frontend

```bash
cd frontend
cp .env.local.example .env.local   # optional; defaults to http://localhost:8080
npm install
npm run dev
```

Open **http://localhost:3000**, write a journal entry (or click a sample), and hit
**Generate playlist**.

---

## API

### `POST /api/analyze`

Request:

```json
{ "text": "Today was amazing, I feel so happy and grateful!", "limit": 12 }
```

Response (abridged):

```json
{
  "mood": {
    "mood": "JOYFUL",
    "label": "Joyful",
    "emoji": "😄",
    "color": "#FDB833",
    "valence": 0.78,
    "energy": 0.71,
    "confidence": 0.83,
    "keywords": ["amazing", "happy", "grateful"]
  },
  "playlist": [
    { "id": "…", "name": "Happy", "artists": ["Pharrell Williams"], "spotifyUrl": "…" }
  ],
  "query": "happy hits genre:\"pop\"",
  "source": "fallback",
  "playlistName": "Sunshine on Repeat"
}
```

### `GET /api/health`

Returns `{ "status": "ok", "spotifyConfigured": <bool> }`.

---

## Configuration reference

**Backend** (env vars / `application.yml`):

| Variable | Default | Description |
|----------|---------|-------------|
| `SPOTIFY_CLIENT_ID` | _(empty)_ | Spotify app client id |
| `SPOTIFY_CLIENT_SECRET` | _(empty)_ | Spotify app client secret |
| `SPOTIFY_MARKET` | `US` | ISO market code for search results |
| `APP_CORS_ALLOWED_ORIGINS` | `http://localhost:3000` | Comma-separated allowed origins |
| `SERVER_PORT` | `8080` | Backend port |

**Frontend** (`.env.local`):

| Variable | Default | Description |
|----------|---------|-------------|
| `NEXT_PUBLIC_API_BASE_URL` | `http://localhost:8080` | Backend base URL |

---

## Tests

```bash
cd backend && ./mvnw test
```

Covers the sentiment analyzer (mood classification, negation handling, empty input).
