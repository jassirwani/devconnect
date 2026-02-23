package com.portal.devconnect.model;

import java.time.Instant;

public class DeveloperAccount {
    private final String id;
    private final String fullName;
    private final String email;
    private final String passwordHash;
    private final String company;
    private final String useCase;
    private final String role;
    private final String consumerCategory;
    private final String accountStatus;
    private final Instant createdAt;
    private final DeveloperCredential credentials;

    public DeveloperAccount(String id,
                            String fullName,
                            String email,
                            String passwordHash,
                            String company,
                            String useCase,
                            String role,
                            String consumerCategory,
                            String accountStatus,
                            Instant createdAt,
                            DeveloperCredential credentials) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.company = company;
        this.useCase = useCase;
        this.role = role;
        this.consumerCategory = consumerCategory;
        this.accountStatus = accountStatus;
        this.createdAt = createdAt;
        this.credentials = credentials;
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

    public String getPasswordHash() {
        return passwordHash;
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

    public String getAccountStatus() {
        return accountStatus;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public DeveloperCredential getCredentials() {
        return credentials;
    }
}
