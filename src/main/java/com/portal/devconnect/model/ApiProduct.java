package com.portal.devconnect.model;

public class ApiProduct {
    private final String id;
    private final String name;
    private final String description;
    private final String basePath;
    private final String version;
    private final String plan;

    public ApiProduct(String id, String name, String description, String basePath, String version, String plan) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.basePath = basePath;
        this.version = version;
        this.plan = plan;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getBasePath() {
        return basePath;
    }

    public String getVersion() {
        return version;
    }

    public String getPlan() {
        return plan;
    }
}
