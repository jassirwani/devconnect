package com.portal.devconnect.dto.portal;

import java.time.Instant;

public class AppSubscriptionProfileResponse {
    private final String apiId;
    private final String apiName;
    private final String status;
    private final Instant subscribedAt;
    private final String clientId;
    private final String clientSecret;
    private final String apiKey;

    public AppSubscriptionProfileResponse(String apiId,
                                          String apiName,
                                          String status,
                                          Instant subscribedAt,
                                          String clientId,
                                          String clientSecret,
                                          String apiKey) {
        this.apiId = apiId;
        this.apiName = apiName;
        this.status = status;
        this.subscribedAt = subscribedAt;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.apiKey = apiKey;
    }

    public String getApiId() {
        return apiId;
    }

    public String getApiName() {
        return apiName;
    }

    public String getStatus() {
        return status;
    }

    public Instant getSubscribedAt() {
        return subscribedAt;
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
