package com.tejasnirman.marketplace;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PropertyRepository extends JpaRepository<PropertyEntity, UUID> {
    List<PropertyEntity> findAllByOrderByCreatedAtDesc();
    Optional<PropertyEntity> findBySlug(String slug);
}
