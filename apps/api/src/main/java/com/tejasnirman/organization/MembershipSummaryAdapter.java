package com.tejasnirman.organization;

import com.tejasnirman.authorization.PermissionEntity;
import com.tejasnirman.authorization.RoleEntity;
import com.tejasnirman.authorization.RoleRepository;
import com.tejasnirman.identity.MembershipSummaryPort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Component
public class MembershipSummaryAdapter implements MembershipSummaryPort {
    private final OrganizationMembershipRepository membershipRepository;
    private final OrganizationRepository organizationRepository;
    private final RoleRepository roleRepository;

    public MembershipSummaryAdapter(
            OrganizationMembershipRepository membershipRepository,
            OrganizationRepository organizationRepository,
            RoleRepository roleRepository
    ) {
        this.membershipRepository = membershipRepository;
        this.organizationRepository = organizationRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrgMembershipView> listMembershipsForUser(UUID userId) {
        List<OrganizationMembershipEntity> memberships = membershipRepository.findByUserIdAndStatus(userId, "ACTIVE");
        List<OrgMembershipView> views = new ArrayList<>();
        for (OrganizationMembershipEntity m : memberships) {
            OrganizationEntity org = organizationRepository.findById(m.getOrganizationId()).orElse(null);
            RoleEntity role = roleRepository.findById(m.getRoleId()).orElse(null);
            if (org == null || role == null) continue;
            List<String> perms = role.getPermissions().stream()
                    .map(PermissionEntity::getCode)
                    .sorted()
                    .toList();
            views.add(new OrgMembershipView(
                    org.getId(),
                    org.getName(),
                    org.getSlug(),
                    org.getOrgType(),
                    role.getCode(),
                    role.getName(),
                    perms
            ));
        }
        views.sort(Comparator.comparing(OrgMembershipView::organizationName));
        return views;
    }
}
