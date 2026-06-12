package com.moodtunes.service;

import com.moodtunes.dto.MoodResult;
import com.moodtunes.dto.PlaylistResponse;
import com.moodtunes.dto.Track;
import com.moodtunes.model.Mood;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Orchestrates the end-to-end flow: analyze the journal entry, then build a
 * playlist for the detected mood — preferring live Spotify results and falling
 * back to the curated library when Spotify is unavailable.
 */
@Service
public class PlaylistService {

    private static final int DEFAULT_LIMIT = 12;
    private static final int MAX_LIMIT = 30;

    private final SentimentAnalyzer analyzer;
    private final SpotifyService spotify;
    private final FallbackTrackLibrary fallback;

    public PlaylistService(SentimentAnalyzer analyzer, SpotifyService spotify, FallbackTrackLibrary fallback) {
        this.analyzer = analyzer;
        this.spotify = spotify;
        this.fallback = fallback;
    }

    public PlaylistResponse generate(String text, Integer requestedLimit) {
        int limit = clampLimit(requestedLimit);
        MoodResult mood = analyzer.analyze(text);
        Mood moodEnum = Mood.valueOf(mood.mood());

        // Seed query variation from the entry so re-running similar text stays stable
        // but different entries surface different keywords/genres.
        int seed = Math.abs((text == null ? "" : text).hashCode());
        String query = spotify.buildQuery(moodEnum, seed);

        List<Track> tracks = spotify.searchTracks(query, limit);
        String source = "spotify";
        if (tracks.isEmpty()) {
            tracks = fallback.forMood(moodEnum, limit);
            source = "fallback";
        }

        return new PlaylistResponse(mood, tracks, query, source, playlistName(moodEnum));
    }

    private int clampLimit(Integer requested) {
        if (requested == null) {
            return DEFAULT_LIMIT;
        }
        return Math.max(1, Math.min(requested, MAX_LIMIT));
    }

    private String playlistName(Mood mood) {
        return switch (mood) {
            case JOYFUL -> "Sunshine on Repeat";
            case CONTENT -> "Easy & Good";
            case CALM -> "Quiet Hours";
            case ROMANTIC -> "Hearts & Slow Dances";
            case REFLECTIVE -> "Late Night Thoughts";
            case SAD -> "A Soft Place to Land";
            case ANXIOUS -> "Breathe Easy";
            case ANGRY -> "Let It Out";
            case ENERGETIC -> "Full Throttle";
            case NEUTRAL -> "Today's Mix";
        };
    }
}
