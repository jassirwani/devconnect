package com.portal.devconnect.dto.admin;

import com.portal.devconnect.dto.portal.EndpointScopeSelection;

import java.time.Instant;
import java.util.List;

public class AdminSubscriptionResponse {
    private final String appId;
    private final String appName;
    private final String ownerId;
    private final String ownerEmail;
    private final String apiId;
    private final String apiName;
    private final String status;
    private final Instant requestedAt;
    private final List<EndpointScopeSelection> endpointSelections;

    public AdminSubscriptionResponse(String appId,
                                     String appName,
                                     String ownerId,
                                     String ownerEmail,
                                     String apiId,
                                     String apiName,
                                     String status,
                                     Instant requestedAt,
                                     List<EndpointScopeSelection> endpointSelections) {
        this.appId = appId;
        this.appName = appName;
        this.ownerId = ownerId;
        this.ownerEmail = ownerEmail;
        this.apiId = apiId;
        this.apiName = apiName;
        this.status = status;
        this.requestedAt = requestedAt;
        this.endpointSelections = endpointSelections;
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

    public List<EndpointScopeSelection> getEndpointSelections() {
        return endpointSelections;
    }
}
