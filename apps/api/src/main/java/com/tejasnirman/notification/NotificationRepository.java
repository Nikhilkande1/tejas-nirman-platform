package com.tejasnirman.notification;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<NotificationEntity, UUID> {
    List<NotificationEntity> findTop30ByUserIdOrderByCreatedAtDesc(UUID userId);
    Optional<NotificationEntity> findByIdAndUserId(UUID id, UUID userId);
}
