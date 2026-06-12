package com.moodtunes.model;

import java.util.List;

/**
 * A mood sits on a valence (negative..positive) / energy (calm..intense) plane.
 * Each mood carries presentation metadata plus the seeds we use to query Spotify.
 */
public enum Mood {

    JOYFUL(
            "Joyful",
            "Bright, upbeat and full of energy.",
            "#FDB833",
            "😄",
            List.of("pop", "dance", "happy"),
            List.of("feel good", "happy hits", "good vibes")),

    CONTENT(
            "Content",
            "Warm, settled and at ease.",
            "#7BC47F",
            "😊",
            List.of("acoustic", "indie", "folk"),
            List.of("sunny day", "easy going", "mellow")),

    CALM(
            "Calm",
            "Relaxed, peaceful and low key.",
            "#6FB3D6",
            "😌",
            List.of("ambient", "chill", "lo-fi"),
            List.of("calm", "peaceful piano", "chillout")),

    ROMANTIC(
            "Romantic",
            "Tender, affectionate and warm.",
            "#E879A6",
            "🩷",
            List.of("r-n-b", "soul", "love"),
            List.of("love songs", "romance", "slow jams")),

    REFLECTIVE(
            "Reflective",
            "Thoughtful, introspective and quiet.",
            "#9C8FC4",
            "🧘",
            List.of("singer-songwriter", "indie", "piano"),
            List.of("introspective", "late night", "thoughtful")),

    SAD(
            "Sad",
            "Heavy, melancholic and slow.",
            "#5C7AA8",
            "😢",
            List.of("sad", "acoustic", "indie"),
            List.of("sad songs", "melancholy", "heartbreak")),

    ANXIOUS(
            "Anxious",
            "Restless, tense and uneasy.",
            "#C98A5E",
            "😟",
            List.of("ambient", "post-rock", "instrumental"),
            List.of("calm anxiety", "soothing", "focus relax")),

    ANGRY(
            "Angry",
            "Intense, charged and powerful.",
            "#D9534F",
            "😠",
            List.of("rock", "metal", "punk"),
            List.of("rage", "hard rock", "adrenaline")),

    ENERGETIC(
            "Energetic",
            "Driven, pumped and ready to move.",
            "#F0673A",
            "⚡",
            List.of("work-out", "edm", "dance"),
            List.of("workout", "power hour", "hype")),

    NEUTRAL(
            "Neutral",
            "Balanced and even.",
            "#9AA0A6",
            "🎵",
            List.of("pop", "indie"),
            List.of("popular", "mixed mood", "discover"));

    private final String label;
    private final String description;
    private final String color;
    private final String emoji;
    private final List<String> genres;
    private final List<String> searchKeywords;

    Mood(String label, String description, String color, String emoji,
         List<String> genres, List<String> searchKeywords) {
        this.label = label;
        this.description = description;
        this.color = color;
        this.emoji = emoji;
        this.genres = genres;
        this.searchKeywords = searchKeywords;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }

    public String getColor() {
        return color;
    }

    public String getEmoji() {
        return emoji;
    }

    public List<String> getGenres() {
        return genres;
    }

    public List<String> getSearchKeywords() {
        return searchKeywords;
    }
}
