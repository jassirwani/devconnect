package com.portal.devconnect.dto.portal;

import jakarta.validation.constraints.NotBlank;

public class AppUpdateRequest {
    @NotBlank
    private String appName;

    private String appDescription;

    public String getAppName() {
        return appName;
    }

    public void setAppName(String appName) {
        this.appName = appName;
    }

    public String getAppDescription() {
        return appDescription;
    }

    public void setAppDescription(String appDescription) {
        this.appDescription = appDescription;
    }
}
