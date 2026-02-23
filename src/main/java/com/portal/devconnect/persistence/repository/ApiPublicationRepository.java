package com.portal.devconnect.persistence.repository;

import com.portal.devconnect.persistence.entity.ApiPublicationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApiPublicationRepository extends JpaRepository<ApiPublicationEntity, String> {
}
