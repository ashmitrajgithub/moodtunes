package com.moodtunes.dto;

import java.util.List;

/**
 * Full response for an analyze-and-generate request.
 *
 * @param mood        the detected mood and its scores
 * @param playlist    suggested tracks for that mood
 * @param query       the search query used against Spotify (useful for debugging)
 * @param source      "spotify" when results came from the live API, "fallback" otherwise
 * @param playlistName a friendly generated name for the playlist
 */
public record PlaylistResponse(
        MoodResult mood,
        List<Track> playlist,
        String query,
        String source,
        String playlistName
) {
}
