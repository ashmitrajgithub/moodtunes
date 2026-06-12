import type { PlaylistResponse, Track } from "@/lib/types";

function formatDuration(ms: number | null): string {
  if (!ms || ms <= 0) return "";
  const totalSeconds = Math.round(ms / 1000);
  const m = Math.floor(totalSeconds / 60);
  const s = totalSeconds % 60;
  return `${m}:${s.toString().padStart(2, "0")}`;
}

function TrackRow({ track, index }: { track: Track; index: number }) {
  return (
    <a
      className="track"
      href={track.spotifyUrl || "#"}
      target="_blank"
      rel="noopener noreferrer"
    >
      <span className="track-index">{index + 1}</span>
      {track.albumArt ? (
        // eslint-disable-next-line @next/next/no-img-element
        <img className="track-art" src={track.albumArt} alt={track.album} />
      ) : (
        <span className="track-art" aria-hidden>
          🎵
        </span>
      )}
      <div className="track-info">
        <div className="track-name">{track.name}</div>
        <div className="track-artist">{track.artists.join(", ")}</div>
      </div>
      <span className="track-duration">{formatDuration(track.durationMs)}</span>
      <span className="track-open">Open ↗</span>
    </a>
  );
}

export default function Playlist({ data }: { data: PlaylistResponse }) {
  const isLive = data.source === "spotify";
  return (
    <div className="panel" style={{ ["--mood" as string]: data.mood.color }}>
      <div className="playlist-header">
        <h3>🎧 {data.playlistName}</h3>
        <span className={`source-tag ${isLive ? "live" : ""}`}>
          {isLive ? "● Live from Spotify" : "Curated picks (offline)"}
        </span>
      </div>
      <div className="track-list">
        {data.playlist.map((t, i) => (
          <TrackRow key={t.id} track={t} index={i} />
        ))}
      </div>
    </div>
  );
}
