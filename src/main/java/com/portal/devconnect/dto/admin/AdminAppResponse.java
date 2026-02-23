package com.portal.devconnect.dto.admin;

import java.time.Instant;

public class AdminAppResponse {
    private final String appId;
    private final String appName;
    private final String appDescription;
    private final String appStatus;
    private final String ownerId;
    private final String ownerEmail;
    private final Instant createdAt;
    private final long activeSubscriptions;

    public AdminAppResponse(String appId,
                            String appName,
                            String appDescription,
                            String appStatus,
                            String ownerId,
                            String ownerEmail,
                            Instant createdAt,
                            long activeSubscriptions) {
        this.appId = appId;
        this.appName = appName;
        this.appDescription = appDescription;
        this.appStatus = appStatus;
        this.ownerId = ownerId;
        this.ownerEmail = ownerEmail;
        this.createdAt = createdAt;
        this.activeSubscriptions = activeSubscriptions;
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

    public String getAppStatus() {
        return appStatus;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public String getOwnerEmail() {
        return ownerEmail;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public long getActiveSubscriptions() {
        return activeSubscriptions;
    }
}
