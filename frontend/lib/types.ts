export interface MoodResult {
  mood: string;
  label: string;
  description: string;
  emoji: string;
  color: string;
  valence: number;
  energy: number;
  confidence: number;
  keywords: string[];
}

export interface Track {
  id: string;
  name: string;
  artists: string[];
  album: string;
  albumArt: string | null;
  previewUrl: string | null;
  spotifyUrl: string;
  durationMs: number | null;
}

export interface PlaylistResponse {
  mood: MoodResult;
  playlist: Track[];
  query: string;
  source: "spotify" | "fallback";
  playlistName: string;
}
