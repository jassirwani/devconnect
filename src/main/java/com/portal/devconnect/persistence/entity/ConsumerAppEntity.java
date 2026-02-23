package com.portal.devconnect.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(
        name = "consumer_apps",
        indexes = {
                @Index(name = "idx_consumer_apps_developer_id", columnList = "developer_id")
        }
)
public class ConsumerAppEntity {

    @Id
    @Column(name = "app_id", nullable = false, updatable = false, length = 32)
    private String appId;

    @Column(name = "developer_id", nullable = false, length = 32)
    private String developerId;

    @Column(name = "app_name", nullable = false, length = 160)
    private String appName;

    @Column(name = "app_description", nullable = false, length = 400)
    private String appDescription;

    @Column(name = "status", nullable = false, length = 32)
    private String status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "client_id", length = 32)
    private String clientId;

    @Column(name = "client_secret", length = 40)
    private String clientSecret;

    @Column(name = "api_key", length = 40)
    private String apiKey;

    public ConsumerAppEntity() {
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(String developerId) {
        this.developerId = developerId;
    }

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

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getClientSecret() {
        return clientSecret;
    }

    public void setClientSecret(String clientSecret) {
        this.clientSecret = clientSecret;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }
}
