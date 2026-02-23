package com.portal.devconnect.dto.admin;

import jakarta.validation.constraints.NotBlank;

public class AdminApiPublicationRequest {
    private boolean published;

    @NotBlank
    private String audience;

    public boolean isPublished() {
        return published;
    }

    public void setPublished(boolean published) {
        this.published = published;
    }

    public String getAudience() {
        return audience;
    }

    public void setAudience(String audience) {
        this.audience = audience;
    }
}
