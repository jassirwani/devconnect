package com.portal.devconnect.dto.portal;

import java.time.Instant;

public class AppSummaryResponse {
    private final String appId;
    private final String appName;
    private final String appDescription;
    private final String status;
    private final Instant createdAt;
    private final int subscriptionCount;
    private final boolean credentialsIssued;

    public AppSummaryResponse(String appId,
                              String appName,
                              String appDescription,
                              String status,
                              Instant createdAt,
                              int subscriptionCount,
                              boolean credentialsIssued) {
        this.appId = appId;
        this.appName = appName;
        this.appDescription = appDescription;
        this.status = status;
        this.createdAt = createdAt;
        this.subscriptionCount = subscriptionCount;
        this.credentialsIssued = credentialsIssued;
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

    public int getSubscriptionCount() {
        return subscriptionCount;
    }

    public boolean isCredentialsIssued() {
        return credentialsIssued;
    }
}
