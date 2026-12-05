package com.tejasnirman.marketplace;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BusinessCategoryRepository extends JpaRepository<BusinessCategoryEntity, String> {
    List<BusinessCategoryEntity> findAllByOrderBySortOrderAsc();
}
