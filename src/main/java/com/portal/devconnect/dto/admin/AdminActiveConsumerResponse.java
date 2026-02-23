package com.portal.devconnect.dto.admin;

import java.time.Instant;
import java.util.List;

public class AdminActiveConsumerResponse {
    private final String consumerId;
    private final String fullName;
    private final String email;
    private final String consumerCategory;
    private final String accountStatus;
    private final List<AdminActiveAppResponse> applications;

    public AdminActiveConsumerResponse(String consumerId,
                                       String fullName,
                                       String email,
                                       String consumerCategory,
                                       String accountStatus,
                                       List<AdminActiveAppResponse> applications) {
        this.consumerId = consumerId;
        this.fullName = fullName;
        this.email = email;
        this.consumerCategory = consumerCategory;
        this.accountStatus = accountStatus;
        this.applications = applications;
    }

    public String getConsumerId() {
        return consumerId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getConsumerCategory() {
        return consumerCategory;
    }

    public String getAccountStatus() {
        return accountStatus;
    }

    public List<AdminActiveAppResponse> getApplications() {
        return applications;
    }

    public static class AdminActiveAppResponse {
        private final String appId;
        private final String appName;
        private final String status;
        private final Instant createdAt;
        private final long activeSubscriptions;

        public AdminActiveAppResponse(String appId,
                                      String appName,
                                      String status,
                                      Instant createdAt,
                                      long activeSubscriptions) {
            this.appId = appId;
            this.appName = appName;
            this.status = status;
            this.createdAt = createdAt;
            this.activeSubscriptions = activeSubscriptions;
        }

        public String getAppId() {
            return appId;
        }

        public String getAppName() {
            return appName;
        }

        public String getStatus() {
            return status;
        }

        public Instant getCreatedAt() {
            return createdAt;
        }

        public long getActiveSubscriptions() {
            return activeSubscriptions;
        }
    }
}
