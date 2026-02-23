package com.portal.devconnect.dto.admin;

import java.time.Instant;

public class AdminConsumerResponse {
    private final String id;
    private final String fullName;
    private final String email;
    private final String company;
    private final String role;
    private final String consumerCategory;
    private final String accountStatus;
    private final Instant createdAt;

    public AdminConsumerResponse(String id,
                                 String fullName,
                                 String email,
                                 String company,
                                 String role,
                                 String consumerCategory,
                                 String accountStatus,
                                 Instant createdAt) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.company = company;
        this.role = role;
        this.consumerCategory = consumerCategory;
        this.accountStatus = accountStatus;
        this.createdAt = createdAt;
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

    public String getRole() {
        return role;
    }

    public String getConsumerCategory() {
        return consumerCategory;
    }

    public String getAccountStatus() {
        return accountStatus;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
