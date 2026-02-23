package com.portal.devconnect.persistence.repository;

import com.portal.devconnect.persistence.entity.ConsumerAppEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConsumerAppRepository extends JpaRepository<ConsumerAppEntity, String> {
    List<ConsumerAppEntity> findByDeveloperIdOrderByCreatedAtDesc(String developerId);
    Optional<ConsumerAppEntity> findByAppIdAndDeveloperId(String appId, String developerId);
    Optional<ConsumerAppEntity> findByAppId(String appId);
    List<ConsumerAppEntity> findAllByOrderByCreatedAtDesc();
}
