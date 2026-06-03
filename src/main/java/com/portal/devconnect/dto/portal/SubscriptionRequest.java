package com.portal.devconnect.dto.portal;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

public class SubscriptionRequest {
    @NotBlank
    private String apiId;

    @NotBlank
    private String appId;

    private List<EndpointScopeSelection> endpointSelections;

    public String getApiId() {
        return apiId;
    }

    public void setApiId(String apiId) {
        this.apiId = apiId;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public List<EndpointScopeSelection> getEndpointSelections() {
        return endpointSelections;
    }

    public void setEndpointSelections(List<EndpointScopeSelection> endpointSelections) {
        this.endpointSelections = endpointSelections;
    }
}
