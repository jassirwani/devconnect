package com.portal.devconnect.model;

import java.time.Instant;

public class ConsumerApp {
    private final String appId;
    private final String developerId;
    private final String appName;
    private final String appDescription;
    private final Instant createdAt;
    private final CredentialSet credentials;

    public ConsumerApp(String appId,
                       String developerId,
                       String appName,
                       String appDescription,
                       Instant createdAt,
                       CredentialSet credentials) {
        this.appId = appId;
        this.developerId = developerId;
        this.appName = appName;
        this.appDescription = appDescription;
        this.createdAt = createdAt;
        this.credentials = credentials;
    }

    public String getAppId() {
        return appId;
    }

    public String getDeveloperId() {
        return developerId;
    }

    public String getAppName() {
        return appName;
    }

    public String getAppDescription() {
        return appDescription;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public CredentialSet getCredentials() {
        return credentials;
    }
}
