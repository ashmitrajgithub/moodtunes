package com.moodtunes.controller;

import com.moodtunes.dto.AnalyzeRequest;
import com.moodtunes.dto.PlaylistResponse;
import com.moodtunes.service.PlaylistService;
import com.moodtunes.service.SpotifyService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class PlaylistController {

    private final PlaylistService playlistService;
    private final SpotifyService spotifyService;

    public PlaylistController(PlaylistService playlistService, SpotifyService spotifyService) {
        this.playlistService = playlistService;
        this.spotifyService = spotifyService;
    }

    /** Analyze a journal entry and generate a mood-matched playlist. */
    @PostMapping("/analyze")
    public PlaylistResponse analyze(@Valid @RequestBody AnalyzeRequest request) {
        return playlistService.generate(request.text(), request.limit());
    }

    /** Lightweight health/status endpoint; reports whether Spotify is wired up. */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "ok",
                "spotifyConfigured", spotifyService.isConfigured()
        ));
    }
}
