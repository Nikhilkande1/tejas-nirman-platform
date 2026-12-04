package com.tejasnirman.organization;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CityRepository extends JpaRepository<CityEntity, UUID> {
    List<CityEntity> findByActiveTrueOrderByPilotDescNameAsc();
}
