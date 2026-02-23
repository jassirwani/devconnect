package com.portal.devconnect.persistence.repository;

import com.portal.devconnect.persistence.entity.DeveloperAccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface DeveloperAccountRepository extends JpaRepository<DeveloperAccountEntity, String> {
    Optional<DeveloperAccountEntity> findByEmail(String email);
    boolean existsByEmail(String email);
    List<DeveloperAccountEntity> findAllByOrderByCreatedAtDesc();
}
