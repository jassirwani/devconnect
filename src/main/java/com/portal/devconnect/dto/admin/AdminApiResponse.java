package com.portal.devconnect.dto.admin;

public class AdminApiResponse {
    private final String id;
    private final String name;
    private final String plan;
    private final String audience;
    private final boolean published;

    public AdminApiResponse(String id, String name, String plan, String audience, boolean published) {
        this.id = id;
        this.name = name;
        this.plan = plan;
        this.audience = audience;
        this.published = published;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPlan() {
        return plan;
    }

    public String getAudience() {
        return audience;
    }

    public boolean isPublished() {
        return published;
    }
}
