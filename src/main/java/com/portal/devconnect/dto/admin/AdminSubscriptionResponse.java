package com.portal.devconnect.dto.admin;

import java.time.Instant;

public class AdminSubscriptionResponse {
    private final String appId;
    private final String appName;
    private final String ownerId;
    private final String ownerEmail;
    private final String apiId;
    private final String apiName;
    private final String status;
    private final Instant requestedAt;

    public AdminSubscriptionResponse(String appId,
                                     String appName,
                                     String ownerId,
                                     String ownerEmail,
                                     String apiId,
                                     String apiName,
                                     String status,
                                     Instant requestedAt) {
        this.appId = appId;
        this.appName = appName;
        this.ownerId = ownerId;
        this.ownerEmail = ownerEmail;
        this.apiId = apiId;
        this.apiName = apiName;
        this.status = status;
        this.requestedAt = requestedAt;
    }

    public String getAppId() {
        return appId;
    }

    public String getAppName() {
        return appName;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public String getOwnerEmail() {
        return ownerEmail;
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

    public Instant getRequestedAt() {
        return requestedAt;
    }
}
