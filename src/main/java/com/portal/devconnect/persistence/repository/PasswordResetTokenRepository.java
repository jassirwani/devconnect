package com.portal.devconnect.persistence.repository;

import com.portal.devconnect.persistence.entity.PasswordResetTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetTokenEntity, String> {
    List<PasswordResetTokenEntity> findByAccountIdAndUsedAtIsNull(String accountId);

    Optional<PasswordResetTokenEntity> findFirstByAccountIdAndUsedAtIsNullAndExpiresAtAfterOrderByCreatedAtDesc(
            String accountId,
            Instant now
    );
}
