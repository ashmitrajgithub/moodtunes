package com.moodtunes.service;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Spotify API credentials, bound from the {@code spotify.*} configuration
 * (typically supplied via SPOTIFY_CLIENT_ID / SPOTIFY_CLIENT_SECRET env vars).
 * When either value is blank the app runs in offline/fallback mode.
 */
@Component
@ConfigurationProperties(prefix = "spotify")
public class SpotifyProperties {

    private String clientId = "";
    private String clientSecret = "";
    private String market = "US";

    public boolean isConfigured() {
        return clientId != null && !clientId.isBlank()
                && clientSecret != null && !clientSecret.isBlank();
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getClientSecret() {
        return clientSecret;
    }

    public void setClientSecret(String clientSecret) {
        this.clientSecret = clientSecret;
    }

    public String getMarket() {
        return market;
    }

    public void setMarket(String market) {
        this.market = market;
    }
}
