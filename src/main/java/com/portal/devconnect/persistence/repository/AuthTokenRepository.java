package com.portal.devconnect.persistence.repository;

import com.portal.devconnect.persistence.entity.AuthTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthTokenRepository extends JpaRepository<AuthTokenEntity, String> {
}
