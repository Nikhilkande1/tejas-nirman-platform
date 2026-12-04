package com.tejasnirman.identity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserSessionRepository extends JpaRepository<UserSessionEntity, UUID> {
    Optional<UserSessionEntity> findByRefreshTokenHash(String refreshTokenHash);

    List<UserSessionEntity> findByUserIdAndRevokedAtIsNullAndExpiresAtAfterOrderByCreatedAtDesc(
            UUID userId, OffsetDateTime now);

    Optional<UserSessionEntity> findByIdAndUserId(UUID id, UUID userId);

    boolean existsByIdAndUserIdAndRevokedAtIsNullAndExpiresAtAfter(
            UUID id, UUID userId, OffsetDateTime now);

    @Modifying
    @Query("UPDATE UserSessionEntity s SET s.revokedAt = :now WHERE s.userId = :userId AND s.revokedAt IS NULL")
    void revokeAllActiveByUserId(@Param("userId") UUID userId, @Param("now") OffsetDateTime now);
}
