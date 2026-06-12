import type { MoodResult } from "@/lib/types";

function Meter({ label, value, left, right }: { label: string; value: number; left: string; right: string }) {
  const pct = Math.round(value * 100);
  return (
    <div>
      <div className="meter-label">
        <span>{left}</span>
        <span>{right}</span>
      </div>
      <div className="meter-track">
        <div className="meter-fill" style={{ width: `${pct}%` }} />
      </div>
    </div>
  );
}

export default function MoodCard({ mood }: { mood: MoodResult }) {
  // valence is -1..1; map to 0..1 for the meter.
  const valencePct = (mood.valence + 1) / 2;

  return (
    <div
      className="panel mood-card"
      style={{ ["--mood" as string]: mood.color }}
    >
      <div className="mood-emoji">{mood.emoji}</div>
      <div style={{ flex: 1 }}>
        <div className="mood-meta">
          <h2>{mood.label}</h2>
          <p>{mood.description}</p>
        </div>

        <div className="meters">
          <Meter label="valence" value={valencePct} left="Negative" right="Positive" />
          <Meter label="energy" value={mood.energy} left="Calm" right="Energetic" />
          <Meter label="confidence" value={mood.confidence} left="Confidence" right={`${Math.round(mood.confidence * 100)}%`} />
        </div>

        {mood.keywords.length > 0 && (
          <div className="keywords">
            {mood.keywords.slice(0, 10).map((k) => (
              <span className="keyword" key={k}>
                {k}
              </span>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
