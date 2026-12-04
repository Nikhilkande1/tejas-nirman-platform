package com.tejasnirman.authorization;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface UserPlatformRoleRepository extends JpaRepository<UserPlatformRoleEntity, UserPlatformRoleEntity.PlatformRoleId> {
    List<UserPlatformRoleEntity> findByUserId(UUID userId);
    boolean existsByUserIdAndRoleCodeIn(UUID userId, List<String> roleCodes);
}
