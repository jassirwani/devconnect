package com.portal.devconnect.persistence.repository;

import com.portal.devconnect.persistence.entity.ApiSubscriptionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApiSubscriptionRepository extends JpaRepository<ApiSubscriptionEntity, Long> {
    List<ApiSubscriptionEntity> findByDeveloperIdOrderBySubscribedAtDesc(String developerId);
    boolean existsByAppIdAndApiId(String appId, String apiId);
    long countByAppId(String appId);
    long countByAppIdAndStatus(String appId, String status);
    long deleteByDeveloperIdAndAppIdAndApiId(String developerId, String appId, String apiId);
    Optional<ApiSubscriptionEntity> findByAppIdAndApiId(String appId, String apiId);
    List<ApiSubscriptionEntity> findAllByOrderBySubscribedAtDesc();
}
