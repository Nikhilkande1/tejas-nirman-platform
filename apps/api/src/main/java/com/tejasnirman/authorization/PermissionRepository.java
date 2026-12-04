package com.tejasnirman.authorization;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface PermissionRepository extends JpaRepository<PermissionEntity, UUID> {
    List<PermissionEntity> findAllByOrderByModuleAscCodeAsc();
    List<PermissionEntity> findByCodeIn(Collection<String> codes);
}
