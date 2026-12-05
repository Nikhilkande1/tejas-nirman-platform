package com.tejasnirman.marketplace;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HomeDesignRepository extends JpaRepository<HomeDesignEntity, UUID> {
    List<HomeDesignEntity> findAllByOrderByCreatedAtDesc();
    Optional<HomeDesignEntity> findBySlug(String slug);
}
