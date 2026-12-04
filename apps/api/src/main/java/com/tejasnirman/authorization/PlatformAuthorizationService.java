package com.tejasnirman.authorization;

import com.tejasnirman.shared.DomainException;
import com.tejasnirman.shared.ErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class PlatformAuthorizationService {
    private final UserPlatformRoleRepository platformRoleRepository;

    public PlatformAuthorizationService(UserPlatformRoleRepository platformRoleRepository) {
        this.platformRoleRepository = platformRoleRepository;
    }

    @Transactional(readOnly = true)
    public boolean hasAnyRole(UUID userId, String... roles) {
        return platformRoleRepository.existsByUserIdAndRoleCodeIn(userId, List.of(roles));
    }

    @Transactional(readOnly = true)
    public void requirePlatformRole(UUID userId, String... roles) {
        if (!hasAnyRole(userId, roles)) {
            throw new DomainException(
                    ErrorCode.PERMISSION_DENIED,
                    "Platform administrator or reviewer role required"
            );
        }
    }

    @Transactional(readOnly = true)
    public List<String> listRoles(UUID userId) {
        return platformRoleRepository.findByUserId(userId).stream()
                .map(UserPlatformRoleEntity::getRoleCode)
                .sorted()
                .toList();
    }

    @Transactional
    public void grantRole(UUID userId, String roleCode) {
        var id = new UserPlatformRoleEntity.PlatformRoleId(userId, roleCode);
        if (!platformRoleRepository.existsById(id)) {
            UserPlatformRoleEntity entity = new UserPlatformRoleEntity();
            entity.setUserId(userId);
            entity.setRoleCode(roleCode);
            entity.setGrantedAt(OffsetDateTime.now());
            platformRoleRepository.save(entity);
        }
    }
}
