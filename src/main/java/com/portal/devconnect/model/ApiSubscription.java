package com.portal.devconnect.model;

import java.time.Instant;

public class ApiSubscription {
    private final String developerId;
    private final String appId;
    private final String apiId;
    private final String status;
    private final Instant subscribedAt;
    private final CredentialSet credentials;

    public ApiSubscription(String developerId,
                           String appId,
                           String apiId,
                           String status,
                           Instant subscribedAt,
                           CredentialSet credentials) {
        this.developerId = developerId;
        this.appId = appId;
        this.apiId = apiId;
        this.status = status;
        this.subscribedAt = subscribedAt;
        this.credentials = credentials;
    }

    public String getDeveloperId() {
        return developerId;
    }

    public String getAppId() {
        return appId;
    }

    public String getApiId() {
        return apiId;
    }

    public String getStatus() {
        return status;
    }

    public Instant getSubscribedAt() {
        return subscribedAt;
    }

    public CredentialSet getCredentials() {
        return credentials;
    }
}
