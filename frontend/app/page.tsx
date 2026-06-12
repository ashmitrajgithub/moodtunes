"use client";

import { useState } from "react";
import { analyzeJournal } from "@/lib/api";
import type { PlaylistResponse } from "@/lib/types";
import MoodCard from "@/components/MoodCard";
import Playlist from "@/components/Playlist";

const MAX_CHARS = 5000;

const SAMPLES: { label: string; text: string }[] = [
  {
    label: "😄 Great day",
    text: "Today was amazing! I aced my presentation, my friends surprised me with cake, and we laughed all evening. I feel so grateful and energized — like anything is possible right now.",
  },
  {
    label: "😢 Rough night",
    text: "I feel so lonely tonight. Everything seems heavy and I keep crying for no reason. I miss how things used to be and I just feel empty and tired of trying.",
  },
  {
    label: "😌 Quiet morning",
    text: "A slow, peaceful morning with tea and the rain outside. I feel calm and content, in no rush at all. Just resting, breathing, and watching the world go gently by.",
  },
  {
    label: "🩷 In love",
    text: "I can't stop thinking about them. Every text makes me smile and my heart feels so warm and full. Our date last night was perfect — I think I'm falling, and it feels wonderful.",
  },
];

export default function Home() {
  const [text, setText] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [result, setResult] = useState<PlaylistResponse | null>(null);

  async function handleGenerate() {
    if (!text.trim() || loading) return;
    setLoading(true);
    setError(null);
    try {
      const data = await analyzeJournal(text.trim());
      setResult(data);
    } catch (e) {
      setError(
        e instanceof Error
          ? e.message
          : "Something went wrong. Is the backend running on :8080?"
      );
    } finally {
      setLoading(false);
    }
  }

  return (
    <main className="container">
      <header className="header">
        <span className="badge">🎵 MoodTunes</span>
        <h1 className="title">
          Turn your journal into a <span className="grad">playlist</span>
        </h1>
        <p className="subtitle">
          Write about your day. We&apos;ll read the mood between the lines and
          build a Spotify playlist to match it.
        </p>
      </header>

      <section className="panel editor">
        <textarea
          value={text}
          maxLength={MAX_CHARS}
          placeholder="How was your day? Write a few sentences about how you're feeling…"
          onChange={(e) => setText(e.target.value)}
          onKeyDown={(e) => {
            if ((e.metaKey || e.ctrlKey) && e.key === "Enter") handleGenerate();
          }}
        />
        <div className="editor-footer">
          <span className="char-count">
            {text.length} / {MAX_CHARS} · ⌘/Ctrl + Enter to generate
          </span>
          <div className="row">
            {result && (
              <button
                className="btn btn-ghost"
                onClick={() => {
                  setText("");
                  setResult(null);
                  setError(null);
                }}
              >
                Clear
              </button>
            )}
            <button
              className="btn"
              onClick={handleGenerate}
              disabled={loading || !text.trim()}
            >
              {loading ? (
                <>
                  <span className="spinner" />
                  Analyzing…
                </>
              ) : (
                "Generate playlist"
              )}
            </button>
          </div>
        </div>

        <div className="samples">
          <div className="samples-label">Try an example:</div>
          <div className="row">
            {SAMPLES.map((s) => (
              <button
                key={s.label}
                className="chip"
                onClick={() => {
                  setText(s.text);
                  setResult(null);
                  setError(null);
                }}
              >
                {s.label}
              </button>
            ))}
          </div>
        </div>

        {error && <div className="error">⚠️ {error}</div>}
      </section>

      {result && (
        <section className="results">
          <MoodCard mood={result.mood} />
          <Playlist data={result} />
        </section>
      )}

      <p className="footer-note">
        Built with Next.js + Spring Boot. Sentiment analysis runs on the backend;
        tracks come from the{" "}
        <a
          href="https://developer.spotify.com/documentation/web-api"
          target="_blank"
          rel="noopener noreferrer"
        >
          Spotify Web API
        </a>
        .
      </p>
    </main>
  );
}
