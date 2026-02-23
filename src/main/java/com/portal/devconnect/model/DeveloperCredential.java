package com.portal.devconnect.model;

public class DeveloperCredential {
    private final String clientId;
    private final String clientSecret;
    private final String apiKey;

    public DeveloperCredential(String clientId, String clientSecret, String apiKey) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.apiKey = apiKey;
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
}
