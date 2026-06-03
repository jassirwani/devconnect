package com.portal.devconnect.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;

@Entity
@Table(
        name = "api_subscriptions",
        indexes = {
                @Index(name = "idx_api_subscriptions_developer_id", columnList = "developer_id"),
                @Index(name = "idx_api_subscriptions_app_id", columnList = "app_id")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_api_subscriptions_app_api", columnNames = {"app_id", "api_id"})
        }
)
public class ApiSubscriptionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @Column(name = "developer_id", nullable = false, length = 32)
    private String developerId;

    @Column(name = "app_id", nullable = false, length = 32)
    private String appId;

    @Column(name = "api_id", nullable = false, length = 120)
    private String apiId;

    @Column(name = "status", nullable = false, length = 40)
    private String status;

    @Column(name = "subscribed_at", nullable = false)
    private Instant subscribedAt;

    @Lob
    @Column(name = "requested_scope")
    private String requestedScope;

    public ApiSubscriptionEntity() {
    }

    public Long getId() {
        return id;
    }

    public String getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(String developerId) {
        this.developerId = developerId;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getApiId() {
        return apiId;
    }

    public void setApiId(String apiId) {
        this.apiId = apiId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Instant getSubscribedAt() {
        return subscribedAt;
    }

    public void setSubscribedAt(Instant subscribedAt) {
        this.subscribedAt = subscribedAt;
    }

    public String getRequestedScope() {
        return requestedScope;
    }

    public void setRequestedScope(String requestedScope) {
        this.requestedScope = requestedScope;
    }
}
