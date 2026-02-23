package com.portal.devconnect.dto.portal;

import java.util.List;

public class ApiDetailResponse {
    private final String id;
    private final String name;
    private final String description;
    private final String whatItDoes;
    private final List<String> flow;
    private final List<ApiEndpointDoc> endpoints;
    private final String basePath;
    private final String version;
    private final String plan;

    public ApiDetailResponse(String id,
                             String name,
                             String description,
                             String whatItDoes,
                             List<String> flow,
                             List<ApiEndpointDoc> endpoints,
                             String basePath,
                             String version,
                             String plan) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.whatItDoes = whatItDoes;
        this.flow = flow;
        this.endpoints = endpoints;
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

    public String getWhatItDoes() {
        return whatItDoes;
    }

    public List<String> getFlow() {
        return flow;
    }

    public List<ApiEndpointDoc> getEndpoints() {
        return endpoints;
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
