package com.portal.devconnect.dto.portal;

import jakarta.validation.constraints.NotBlank;

public class SubscriptionRequest {
    @NotBlank
    private String apiId;

    @NotBlank
    private String appId;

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
}
