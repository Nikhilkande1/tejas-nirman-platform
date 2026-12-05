package com.tejasnirman.marketplace;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HomeDesignStyleRepository extends JpaRepository<HomeDesignStyleEntity, UUID> {
    List<HomeDesignStyleEntity> findAllByOrderBySortOrderAsc();
    Optional<HomeDesignStyleEntity> findBySlug(String slug);
}
