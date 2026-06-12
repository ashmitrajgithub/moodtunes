package com.moodtunes.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.moodtunes.dto.Track;
import com.moodtunes.model.Mood;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * Talks to the Spotify Web API using the Client Credentials flow.
 *
 * <p>The Client Credentials flow grants app-level (not user) access, which is
 * enough to search the public catalog. Tokens are cached until shortly before
 * they expire. If credentials are missing or a request fails, callers fall back
 * to {@link FallbackTrackLibrary} so the product still works end-to-end.</p>
 */
@Service
public class SpotifyService {

    private static final Logger log = LoggerFactory.getLogger(SpotifyService.class);

    private static final String TOKEN_URL = "https://accounts.spotify.com/api/token";
    private static final String API_BASE = "https://api.spotify.com/v1";

    private final SpotifyProperties props;
    private final RestClient authClient;
    private final RestClient apiClient;

    private volatile String cachedToken;
    private volatile Instant tokenExpiry = Instant.EPOCH;

    public SpotifyService(SpotifyProperties props) {
        this.props = props;
        this.authClient = RestClient.builder().baseUrl(TOKEN_URL).build();
        this.apiClient = RestClient.builder().baseUrl(API_BASE).build();
    }

    public boolean isConfigured() {
        return props.isConfigured();
    }

    /**
     * Searches Spotify for tracks matching the given query.
     *
     * @return up to {@code limit} tracks, or an empty list on failure (caller falls back).
     */
    public List<Track> searchTracks(String query, int limit) {
        if (!props.isConfigured()) {
            return List.of();
        }
        try {
            String token = accessToken();
            // Spotify caps a single search page at 50 items.
            int pageSize = Math.min(Math.max(limit, 1), 50);
            JsonNode body = apiClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/search")
                            .queryParam("q", query)
                            .queryParam("type", "track")
                            .queryParam("market", props.getMarket())
                            .queryParam("limit", pageSize)
                            .build())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .retrieve()
                    .body(JsonNode.class);

            return parseTracks(body, limit);
        } catch (Exception e) {
            log.warn("Spotify search failed for query '{}': {}", query, e.toString());
            return List.of();
        }
    }

    private List<Track> parseTracks(JsonNode body, int limit) {
        List<Track> tracks = new ArrayList<>();
        if (body == null) {
            return tracks;
        }
        JsonNode items = body.path("tracks").path("items");
        if (!items.isArray()) {
            return tracks;
        }
        for (JsonNode item : items) {
            if (tracks.size() >= limit) {
                break;
            }
            if (item == null || item.isNull() || item.path("id").isMissingNode()) {
                continue;
            }
            List<String> artists = new ArrayList<>();
            for (JsonNode artist : item.path("artists")) {
                artists.add(artist.path("name").asText(""));
            }
            JsonNode images = item.path("album").path("images");
            String albumArt = images.isArray() && images.size() > 0
                    ? images.get(0).path("url").asText(null) : null;

            tracks.add(new Track(
                    item.path("id").asText(),
                    item.path("name").asText(""),
                    artists,
                    item.path("album").path("name").asText(""),
                    albumArt,
                    item.path("preview_url").isNull() ? null : item.path("preview_url").asText(null),
                    item.path("external_urls").path("spotify").asText(""),
                    item.path("duration_ms").asInt(0)
            ));
        }
        return tracks;
    }

    /** Returns a valid bearer token, refreshing via Client Credentials when needed. */
    private synchronized String accessToken() {
        if (cachedToken != null && Instant.now().isBefore(tokenExpiry)) {
            return cachedToken;
        }
        String basic = Base64.getEncoder().encodeToString(
                (props.getClientId() + ":" + props.getClientSecret()).getBytes(StandardCharsets.UTF_8));

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");

        JsonNode body = authClient.post()
                .header(HttpHeaders.AUTHORIZATION, "Basic " + basic)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(JsonNode.class);

        if (body == null || body.path("access_token").isMissingNode()) {
            throw new IllegalStateException("Spotify token response missing access_token");
        }
        cachedToken = body.path("access_token").asText();
        long expiresIn = body.path("expires_in").asLong(3600);
        // Refresh a minute early to avoid edge-of-expiry failures.
        tokenExpiry = Instant.now().plusSeconds(Math.max(expiresIn - 60, 30));
        return cachedToken;
    }

    /** Builds a mood-aware Spotify search query string. Deterministic per call seed. */
    public String buildQuery(Mood mood, int seed) {
        List<String> keywords = mood.getSearchKeywords();
        List<String> genres = mood.getGenres();
        String keyword = keywords.get(Math.floorMod(seed, keywords.size()));
        String genre = genres.get(Math.floorMod(seed, genres.size()));
        return keyword + " genre:\"" + genre + "\"";
    }
}
