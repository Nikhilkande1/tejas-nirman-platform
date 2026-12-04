package com.tejasnirman.organization;

import com.tejasnirman.authorization.PermissionEntity;
import com.tejasnirman.authorization.RoleRepository;
import com.tejasnirman.authorization.TenantAccessPort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class TenantAccessAdapter implements TenantAccessPort {
    private final OrganizationMembershipRepository membershipRepository;
    private final RoleRepository roleRepository;

    public TenantAccessAdapter(
            OrganizationMembershipRepository membershipRepository,
            RoleRepository roleRepository
    ) {
        this.membershipRepository = membershipRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MembershipGrant> findActiveMembership(UUID userId, UUID organizationId) {
        return membershipRepository
                .findByOrganizationIdAndUserIdAndStatus(organizationId, userId, "ACTIVE")
                .flatMap(membership -> roleRepository.findById(membership.getRoleId()).map(role -> {
                    Set<String> perms = role.getPermissions().stream()
                            .map(PermissionEntity::getCode)
                            .collect(Collectors.toSet());
                    return new MembershipGrant(membership.getId(), organizationId, role.getCode(), perms);
                }));
    }
}
