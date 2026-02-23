package com.portal.devconnect.dto.portal;

import java.time.Instant;

public class CredentialRegenerationResponse {
    private final String appId;
    private final String appName;
    private final String clientId;
    private final String clientSecret;
    private final String apiKey;
    private final Instant regeneratedAt;

    public CredentialRegenerationResponse(String appId,
                                          String appName,
                                          String clientId,
                                          String clientSecret,
                                          String apiKey,
                                          Instant regeneratedAt) {
        this.appId = appId;
        this.appName = appName;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.apiKey = apiKey;
        this.regeneratedAt = regeneratedAt;
    }

    public String getAppId() {
        return appId;
    }

    public String getAppName() {
        return appName;
    }

    public String getClientId() {
        return clientId;
    }

    public String getClientSecret() {
        return clientSecret;
    }

    public String getApiKey() {
        return apiKey;
    }

    public Instant getRegeneratedAt() {
        return regeneratedAt;
    }
}
