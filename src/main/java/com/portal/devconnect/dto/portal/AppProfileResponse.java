package com.portal.devconnect.dto.portal;

import java.time.Instant;
import java.util.List;

public class AppProfileResponse {
    private final String appId;
    private final String appName;
    private final String appDescription;
    private final String status;
    private final Instant createdAt;
    private final String clientId;
    private final String clientSecret;
    private final String apiKey;
    private final List<AppSubscriptionProfileResponse> subscriptions;

    public AppProfileResponse(String appId,
                              String appName,
                              String appDescription,
                              String status,
                              Instant createdAt,
                              String clientId,
                              String clientSecret,
                              String apiKey,
                              List<AppSubscriptionProfileResponse> subscriptions) {
        this.appId = appId;
        this.appName = appName;
        this.appDescription = appDescription;
        this.status = status;
        this.createdAt = createdAt;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.apiKey = apiKey;
        this.subscriptions = subscriptions;
    }

    public String getAppId() {
        return appId;
    }

    public String getAppName() {
        return appName;
    }

    public String getAppDescription() {
        return appDescription;
    }

    public String getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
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

    public List<AppSubscriptionProfileResponse> getSubscriptions() {
        return subscriptions;
    }
}
