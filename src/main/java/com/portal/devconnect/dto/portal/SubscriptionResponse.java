package com.portal.devconnect.dto.portal;

import java.time.Instant;
import java.util.List;

public class SubscriptionResponse {
    private final String appId;
    private final String appName;
    private final String apiId;
    private final String apiName;
    private final String status;
    private final Instant subscribedAt;
    private final String clientId;
    private final String clientSecret;
    private final String apiKey;
    private final List<EndpointScopeSelection> endpointSelections;

    public SubscriptionResponse(String appId,
                                String appName,
                                String apiId,
                                String apiName,
                                String status,
                                Instant subscribedAt,
                                String clientId,
                                String clientSecret,
                                String apiKey,
                                List<EndpointScopeSelection> endpointSelections) {
        this.appId = appId;
        this.appName = appName;
        this.apiId = apiId;
        this.apiName = apiName;
        this.status = status;
        this.subscribedAt = subscribedAt;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.apiKey = apiKey;
        this.endpointSelections = endpointSelections;
    }

    public String getAppId() {
        return appId;
    }

    public String getAppName() {
        return appName;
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

    public List<EndpointScopeSelection> getEndpointSelections() {
        return endpointSelections;
    }
}
