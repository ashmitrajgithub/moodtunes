package com.moodtunes.dto;

import java.util.List;

/**
 * A single playlist track surfaced from Spotify (or the curated fallback set).
 *
 * @param id          Spotify track id (or a synthetic id for fallback tracks)
 * @param name        track title
 * @param artists     contributing artist names
 * @param album       album name
 * @param albumArt    cover image URL (may be null)
 * @param previewUrl  30s preview mp3 URL (may be null)
 * @param spotifyUrl  external URL to open the track in Spotify
 * @param durationMs  track length in milliseconds
 */
public record Track(
        String id,
        String name,
        List<String> artists,
        String album,
        String albumArt,
        String previewUrl,
        String spotifyUrl,
        Integer durationMs
) {
}
