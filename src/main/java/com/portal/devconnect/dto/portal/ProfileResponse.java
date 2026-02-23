package com.portal.devconnect.dto.portal;

import java.time.Instant;
import java.util.List;

public class ProfileResponse {
    private final String id;
    private final String fullName;
    private final String email;
    private final String company;
    private final String useCase;
    private final String role;
    private final String consumerCategory;
    private final Instant createdAt;
    private final List<AppProfileResponse> apps;

    public ProfileResponse(String id,
                           String fullName,
                           String email,
                           String company,
                           String useCase,
                           String role,
                           String consumerCategory,
                           Instant createdAt,
                           List<AppProfileResponse> apps) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.company = company;
        this.useCase = useCase;
        this.role = role;
        this.consumerCategory = consumerCategory;
        this.createdAt = createdAt;
        this.apps = apps;
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getCompany() {
        return company;
    }

    public String getUseCase() {
        return useCase;
    }

    public String getRole() {
        return role;
    }

    public String getConsumerCategory() {
        return consumerCategory;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<AppProfileResponse> getApps() {
        return apps;
    }
}
