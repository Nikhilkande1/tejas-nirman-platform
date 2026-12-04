package com.tejasnirman.organization;

import com.tejasnirman.audit.AuditService;
import com.tejasnirman.authorization.RoleEntity;
import com.tejasnirman.authorization.RoleRepository;
import com.tejasnirman.authorization.TenantAuthorizationService;
import com.tejasnirman.identity.AuthService;
import com.tejasnirman.identity.IdentityDtos;
import com.tejasnirman.identity.UserEntity;
import com.tejasnirman.identity.UserRepository;
import com.tejasnirman.shared.DomainException;
import com.tejasnirman.shared.ErrorCode;
import com.tejasnirman.shared.TokenHashUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrganizationService {
    private final OrganizationRepository organizationRepository;
    private final OrganizationBranchRepository branchRepository;
    private final OrganizationMembershipRepository membershipRepository;
    private final OrganizationTeamRepository teamRepository;
    private final TeamMembershipRepository teamMembershipRepository;
    private final OrganizationInvitationRepository invitationRepository;
    private final CityRepository cityRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final TenantAuthorizationService tenantAuth;
    private final AuditService auditService;
    private final AuthService authService;
    private final boolean exposeDevTokens;

    public OrganizationService(
            OrganizationRepository organizationRepository,
            OrganizationBranchRepository branchRepository,
            OrganizationMembershipRepository membershipRepository,
            OrganizationTeamRepository teamRepository,
            TeamMembershipRepository teamMembershipRepository,
            OrganizationInvitationRepository invitationRepository,
            CityRepository cityRepository,
            RoleRepository roleRepository,
            UserRepository userRepository,
            TenantAuthorizationService tenantAuth,
            AuditService auditService,
            AuthService authService,
            @Value("${tn.security.expose-dev-tokens:false}") boolean exposeDevTokens
    ) {
        this.organizationRepository = organizationRepository;
        this.branchRepository = branchRepository;
        this.membershipRepository = membershipRepository;
        this.teamRepository = teamRepository;
        this.teamMembershipRepository = teamMembershipRepository;
        this.invitationRepository = invitationRepository;
        this.cityRepository = cityRepository;
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.tenantAuth = tenantAuth;
        this.auditService = auditService;
        this.authService = authService;
        this.exposeDevTokens = exposeDevTokens;
    }

    @Transactional(readOnly = true)
    public List<OrganizationDtos.CityResponse> listActiveCities() {
        return cityRepository.findByActiveTrueOrderByPilotDescNameAsc()
                .stream()
                .map(OrganizationDtos.CityResponse::from)
                .toList();
    }

    @Transactional
    public OrganizationDtos.OrganizationResponse createOrganization(
            UUID actorUserId,
            UUID sessionId,
            String actorEmail,
            OrganizationDtos.CreateOrganizationRequest req,
            String ipAddress,
            HttpServletResponse response
    ) {
        CityEntity city = cityRepository.findById(req.primaryCityId())
                .orElseThrow(() -> new DomainException(ErrorCode.VALIDATION_FAILED, "Selected city does not exist"));

        RoleEntity ownerRole = roleRepository.findByOrganizationIdIsNullAndCode("ORG_OWNER")
                .orElseThrow(() -> new DomainException(ErrorCode.INTERNAL_ERROR, "System role ORG_OWNER missing"));

        OffsetDateTime now = OffsetDateTime.now();
        OrganizationEntity org = new OrganizationEntity();
        org.setId(UUID.randomUUID());
        org.setName(req.name().trim());
        org.setSlug(generateUniqueSlug(req.name()));
        org.setOrgType(req.orgType());
        org.setGstin(normalizeBlank(req.gstin()));
        org.setPan(normalizeBlank(req.pan()));
        org.setStatus("ACTIVE");
        org.setPrimaryCityId(city.getId());
        org.setCreatedAt(now);
        org.setUpdatedAt(now);
        organizationRepository.save(org);

        OrganizationBranchEntity hq = new OrganizationBranchEntity();
        hq.setId(UUID.randomUUID());
        hq.setOrganizationId(org.getId());
        hq.setName(req.hqBranchName().trim());
        hq.setCityId(city.getId());
        hq.setAddressLine1(req.addressLine1().trim());
        hq.setAddressLine2(normalizeBlank(req.addressLine2()));
        hq.setPincode(req.pincode().trim());
        hq.setHeadquarters(true);
        hq.setCreatedAt(now);
        branchRepository.save(hq);

        OrganizationMembershipEntity membership = new OrganizationMembershipEntity();
        membership.setId(UUID.randomUUID());
        membership.setOrganizationId(org.getId());
        membership.setUserId(actorUserId);
        membership.setRoleId(ownerRole.getId());
        membership.setStatus("ACTIVE");
        membership.setJoinedAt(now);
        membershipRepository.save(membership);

        OrganizationTeamEntity defaultTeam = new OrganizationTeamEntity();
        defaultTeam.setId(UUID.randomUUID());
        defaultTeam.setOrganizationId(org.getId());
        defaultTeam.setName("Procurement & Engineering");
        defaultTeam.setDescription("Default enterprise workspace team");
        defaultTeam.setCreatedAt(now);
        teamRepository.save(defaultTeam);

        TeamMembershipEntity tm = new TeamMembershipEntity();
        tm.setTeamId(defaultTeam.getId());
        tm.setOrganizationId(org.getId());
        tm.setUserId(actorUserId);
        tm.setAddedAt(now);
        teamMembershipRepository.save(tm);

        authService.bindActiveOrganizationQuietly(actorUserId, sessionId, org.getId(), response);

        auditService.record(
                org.getId(),
                actorUserId,
                actorEmail,
                "ORGANIZATION_CREATED",
                "ORGANIZATION",
                org.getId().toString(),
                ipAddress,
                Map.of("name", org.getName(), "city", city.getName())
        );

        return toOrgResponse(org, city.getName());
    }

    @Transactional(readOnly = true)
    public OrganizationDtos.OrganizationResponse getOrganization(UUID actorUserId, UUID orgId) {
        tenantAuth.requirePermission(actorUserId, orgId, "org:read");
        OrganizationEntity org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Organization not found"));
        String cityName = cityRepository.findById(org.getPrimaryCityId()).map(CityEntity::getName).orElse("Unknown");
        return toOrgResponse(org, cityName);
    }

    @Transactional
    public OrganizationDtos.OrganizationResponse updateOrganization(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            OrganizationDtos.UpdateOrganizationRequest req,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "org:update");
        OrganizationEntity org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Organization not found"));
        if (org.getVersion() != req.version()) {
            throw new DomainException(
                    ErrorCode.CONFLICT_OPTIMISTIC_LOCK,
                    "Organization settings were modified by another member. Refresh and try again."
            );
        }
        CityEntity city = cityRepository.findById(req.primaryCityId())
                .orElseThrow(() -> new DomainException(ErrorCode.VALIDATION_FAILED, "Selected city does not exist"));

        org.setName(req.name().trim());
        org.setOrgType(req.orgType());
        org.setPrimaryCityId(city.getId());
        org.setGstin(normalizeBlank(req.gstin()));
        org.setPan(normalizeBlank(req.pan()));
        org.setUpdatedAt(OffsetDateTime.now());
        organizationRepository.saveAndFlush(org);

        auditService.record(
                orgId,
                actorUserId,
                actorEmail,
                "ORGANIZATION_UPDATED",
                "ORGANIZATION",
                orgId.toString(),
                ipAddress,
                Map.of("name", org.getName(), "orgType", org.getOrgType())
        );
        return toOrgResponse(org, city.getName());
    }

    @Transactional(readOnly = true)
    public List<OrganizationDtos.BranchResponse> listBranches(UUID actorUserId, UUID orgId) {
        tenantAuth.requirePermission(actorUserId, orgId, "org:read");
        Map<UUID, String> cityNames = cityRepository.findAll().stream()
                .collect(Collectors.toMap(CityEntity::getId, CityEntity::getName));
        return branchRepository.findByOrganizationIdOrderByHeadquartersDescNameAsc(orgId).stream()
                .map(b -> new OrganizationDtos.BranchResponse(
                        b.getId(),
                        b.getName(),
                        b.getCityId(),
                        cityNames.getOrDefault(b.getCityId(), "Unknown"),
                        b.getAddressLine1(),
                        b.getAddressLine2(),
                        b.getPincode(),
                        b.isHeadquarters()
                ))
                .toList();
    }

    @Transactional
    public OrganizationDtos.BranchResponse createBranch(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            OrganizationDtos.CreateBranchRequest req,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "org:branches:manage");
        CityEntity city = cityRepository.findById(req.cityId())
                .orElseThrow(() -> new DomainException(ErrorCode.VALIDATION_FAILED, "Selected city does not exist"));

        OrganizationBranchEntity branch = new OrganizationBranchEntity();
        branch.setId(UUID.randomUUID());
        branch.setOrganizationId(orgId);
        branch.setName(req.name().trim());
        branch.setCityId(city.getId());
        branch.setAddressLine1(req.addressLine1().trim());
        branch.setAddressLine2(normalizeBlank(req.addressLine2()));
        branch.setPincode(req.pincode().trim());
        branch.setHeadquarters(req.isHeadquarters());
        branch.setCreatedAt(OffsetDateTime.now());
        branchRepository.save(branch);

        auditService.record(
                orgId,
                actorUserId,
                actorEmail,
                "BRANCH_CREATED",
                "BRANCH",
                branch.getId().toString(),
                ipAddress,
                Map.of("name", branch.getName(), "city", city.getName())
        );

        return new OrganizationDtos.BranchResponse(
                branch.getId(),
                branch.getName(),
                branch.getCityId(),
                city.getName(),
                branch.getAddressLine1(),
                branch.getAddressLine2(),
                branch.getPincode(),
                branch.isHeadquarters()
        );
    }

    @Transactional(readOnly = true)
    public List<OrganizationDtos.TeamResponse> listTeams(UUID actorUserId, UUID orgId) {
        tenantAuth.requirePermission(actorUserId, orgId, "team:read");
        List<OrganizationTeamEntity> teams = teamRepository.findByOrganizationIdOrderByNameAsc(orgId);
        List<TeamMembershipEntity> allTm = teamMembershipRepository.findByOrganizationId(orgId);
        Map<UUID, OrganizationMembershipEntity> orgMembersByUser = membershipRepository
                .findByOrganizationIdAndStatusOrderByJoinedAtAsc(orgId, "ACTIVE").stream()
                .collect(Collectors.toMap(OrganizationMembershipEntity::getUserId, m -> m));
        Map<UUID, String> roleCodes = roleRepository.findAvailableForOrganization(orgId).stream()
                .collect(Collectors.toMap(RoleEntity::getId, RoleEntity::getCode));
        Map<UUID, UserEntity> users = userRepository.findAllById(orgMembersByUser.keySet()).stream()
                .collect(Collectors.toMap(UserEntity::getId, u -> u));

        Map<UUID, List<OrganizationDtos.TeamMemberItem>> membersByTeam = new HashMap<>();
        for (TeamMembershipEntity tm : allTm) {
            UserEntity u = users.get(tm.getUserId());
            OrganizationMembershipEntity om = orgMembersByUser.get(tm.getUserId());
            if (u == null || om == null) continue;
            membersByTeam.computeIfAbsent(tm.getTeamId(), k -> new ArrayList<>())
                    .add(new OrganizationDtos.TeamMemberItem(
                            u.getId(),
                            u.getFullName(),
                            u.getEmail(),
                            roleCodes.getOrDefault(om.getRoleId(), "MEMBER")
                    ));
        }

        return teams.stream().map(t -> {
            List<OrganizationDtos.TeamMemberItem> teamMembers = membersByTeam.getOrDefault(t.getId(), List.of());
            return new OrganizationDtos.TeamResponse(
                    t.getId(),
                    t.getName(),
                    t.getDescription(),
                    teamMembers.size(),
                    teamMembers,
                    t.getCreatedAt()
            );
        }).toList();
    }

    @Transactional
    public OrganizationDtos.TeamResponse createTeam(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            OrganizationDtos.CreateTeamRequest req,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "team:manage");
        String name = req.name().trim();
        if (teamRepository.existsByOrganizationIdAndNameIgnoreCase(orgId, name)) {
            throw new DomainException(ErrorCode.RESOURCE_CONFLICT, "A team with this name already exists");
        }
        OrganizationTeamEntity team = new OrganizationTeamEntity();
        team.setId(UUID.randomUUID());
        team.setOrganizationId(orgId);
        team.setName(name);
        team.setDescription(normalizeBlank(req.description()));
        team.setCreatedAt(OffsetDateTime.now());
        teamRepository.save(team);

        auditService.record(
                orgId,
                actorUserId,
                actorEmail,
                "TEAM_CREATED",
                "TEAM",
                team.getId().toString(),
                ipAddress,
                Map.of("name", name)
        );
        return new OrganizationDtos.TeamResponse(
                team.getId(),
                team.getName(),
                team.getDescription(),
                0,
                List.of(),
                team.getCreatedAt()
        );
    }

    @Transactional
    public void addTeamMember(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            UUID teamId,
            UUID targetUserId,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "team:manage");
        OrganizationTeamEntity team = teamRepository.findByIdAndOrganizationId(teamId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Team not found"));
        if (!membershipRepository.existsByOrganizationIdAndUserIdAndStatus(orgId, targetUserId, "ACTIVE")) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "User is not an active member of this organization");
        }
        var id = new TeamMembershipEntity.TeamMemberId(teamId, targetUserId);
        if (!teamMembershipRepository.existsById(id)) {
            TeamMembershipEntity tm = new TeamMembershipEntity();
            tm.setTeamId(teamId);
            tm.setOrganizationId(orgId);
            tm.setUserId(targetUserId);
            tm.setAddedAt(OffsetDateTime.now());
            teamMembershipRepository.save(tm);

            auditService.record(
                    orgId,
                    actorUserId,
                    actorEmail,
                    "TEAM_MEMBER_ADDED",
                    "TEAM",
                    team.getId().toString(),
                    ipAddress,
                    Map.of("targetUserId", targetUserId.toString())
            );
        }
    }

    @Transactional
    public void removeTeamMember(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            UUID teamId,
            UUID targetUserId,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "team:manage");
        OrganizationTeamEntity team = teamRepository.findByIdAndOrganizationId(teamId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Team not found"));
        teamMembershipRepository.deleteByTeamIdAndUserId(teamId, targetUserId);
        auditService.record(
                orgId,
                actorUserId,
                actorEmail,
                "TEAM_MEMBER_REMOVED",
                "TEAM",
                team.getId().toString(),
                ipAddress,
                Map.of("targetUserId", targetUserId.toString())
        );
    }

    @Transactional(readOnly = true)
    public List<OrganizationDtos.MemberResponse> listMembers(UUID actorUserId, UUID orgId) {
        tenantAuth.requirePermission(actorUserId, orgId, "member:read");
        List<OrganizationMembershipEntity> memberships = membershipRepository
                .findByOrganizationIdAndStatusOrderByJoinedAtAsc(orgId, "ACTIVE");
        Map<UUID, UserEntity> users = userRepository
                .findAllById(memberships.stream().map(OrganizationMembershipEntity::getUserId).toList())
                .stream()
                .collect(Collectors.toMap(UserEntity::getId, u -> u));
        Map<UUID, RoleEntity> roles = roleRepository.findAvailableForOrganization(orgId).stream()
                .collect(Collectors.toMap(RoleEntity::getId, r -> r));

        return memberships.stream().map(m -> {
            UserEntity u = users.get(m.getUserId());
            RoleEntity r = roles.get(m.getRoleId());
            return new OrganizationDtos.MemberResponse(
                    m.getId(),
                    m.getUserId(),
                    u != null ? u.getFullName() : "Unknown",
                    u != null ? u.getEmail() : "unknown",
                    u != null ? u.getPhone() : null,
                    m.getRoleId(),
                    r != null ? r.getCode() : "UNKNOWN",
                    r != null ? r.getName() : "Unknown",
                    m.getStatus(),
                    m.getJoinedAt()
            );
        }).toList();
    }

    @Transactional
    public OrganizationDtos.MemberResponse updateMemberRole(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            UUID membershipId,
            UUID newRoleId,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "member:manage");
        OrganizationMembershipEntity membership = membershipRepository.findByIdAndOrganizationId(membershipId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Member not found"));

        RoleEntity currentRole = roleRepository.findById(membership.getRoleId())
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Current role not found"));
        RoleEntity newRole = resolveOrgRole(orgId, newRoleId);

        if ("ORG_OWNER".equals(currentRole.getCode()) && !"ORG_OWNER".equals(newRole.getCode())) {
            long ownerCount = membershipRepository.countByOrganizationIdAndRoleIdAndStatus(orgId, currentRole.getId(), "ACTIVE");
            if (ownerCount <= 1) {
                throw new DomainException(ErrorCode.RESOURCE_CONFLICT, "Organization must retain at least one active owner");
            }
        }

        membership.setRoleId(newRole.getId());
        membershipRepository.save(membership);

        UserEntity u = userRepository.findById(membership.getUserId())
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "User not found"));

        auditService.record(
                orgId,
                actorUserId,
                actorEmail,
                "MEMBER_ROLE_UPDATED",
                "MEMBERSHIP",
                membership.getId().toString(),
                ipAddress,
                Map.of("targetUser", u.getEmail(), "newRole", newRole.getCode())
        );

        return new OrganizationDtos.MemberResponse(
                membership.getId(),
                u.getId(),
                u.getFullName(),
                u.getEmail(),
                u.getPhone(),
                newRole.getId(),
                newRole.getCode(),
                newRole.getName(),
                membership.getStatus(),
                membership.getJoinedAt()
        );
    }

    @Transactional
    public void removeMember(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            UUID membershipId,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "member:manage");
        OrganizationMembershipEntity membership = membershipRepository.findByIdAndOrganizationId(membershipId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Member not found"));
        RoleEntity currentRole = roleRepository.findById(membership.getRoleId()).orElse(null);
        if (currentRole != null && "ORG_OWNER".equals(currentRole.getCode())) {
            long ownerCount = membershipRepository.countByOrganizationIdAndRoleIdAndStatus(orgId, currentRole.getId(), "ACTIVE");
            if (ownerCount <= 1) {
                throw new DomainException(ErrorCode.RESOURCE_CONFLICT, "Cannot remove the sole owner of the organization");
            }
        }
        membership.setStatus("REMOVED");
        membershipRepository.save(membership);
        teamMembershipRepository.deleteByOrganizationIdAndUserId(orgId, membership.getUserId());

        auditService.record(
                orgId,
                actorUserId,
                actorEmail,
                "MEMBER_REMOVED",
                "MEMBERSHIP",
                membership.getId().toString(),
                ipAddress,
                Map.of("targetUserId", membership.getUserId().toString())
        );
    }

    @Transactional(readOnly = true)
    public List<OrganizationDtos.InvitationResponse> listInvitations(UUID actorUserId, UUID orgId) {
        tenantAuth.requirePermission(actorUserId, orgId, "member:read");
        List<OrganizationInvitationEntity> invites = invitationRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId);
        Map<UUID, RoleEntity> roles = roleRepository.findAvailableForOrganization(orgId).stream()
                .collect(Collectors.toMap(RoleEntity::getId, r -> r));
        Map<UUID, UserEntity> inviters = userRepository
                .findAllById(invites.stream().map(OrganizationInvitationEntity::getInvitedByUserId).toList())
                .stream()
                .collect(Collectors.toMap(UserEntity::getId, u -> u));

        return invites.stream().map(inv -> {
            RoleEntity r = roles.get(inv.getRoleId());
            UserEntity inviter = inviters.get(inv.getInvitedByUserId());
            return new OrganizationDtos.InvitationResponse(
                    inv.getId(),
                    inv.getEmail(),
                    inv.getRoleId(),
                    r != null ? r.getCode() : "UNKNOWN",
                    r != null ? r.getName() : "Unknown",
                    inv.getStatus(),
                    inviter != null ? inviter.getFullName() : "Admin",
                    inv.getExpiresAt(),
                    inv.getCreatedAt(),
                    null
            );
        }).toList();
    }

    @Transactional
    public OrganizationDtos.InvitationResponse createInvitation(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            OrganizationDtos.InviteMemberRequest req,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "member:invite");
        String inviteEmail = req.email().trim().toLowerCase();
        RoleEntity role = resolveOrgRole(orgId, req.roleId());

        Optional<UserEntity> existingUser = userRepository.findByEmailIgnoreCase(inviteEmail);
        if (existingUser.isPresent()
                && membershipRepository.existsByOrganizationIdAndUserIdAndStatus(orgId, existingUser.get().getId(), "ACTIVE")) {
            throw new DomainException(ErrorCode.RESOURCE_CONFLICT, "User is already an active member of this organization");
        }
        if (invitationRepository.existsByOrganizationIdAndEmailIgnoreCaseAndStatus(orgId, inviteEmail, "PENDING")) {
            throw new DomainException(ErrorCode.RESOURCE_CONFLICT, "A pending invitation already exists for this email");
        }

        String rawToken = TokenHashUtil.generateOpaqueToken();
        OffsetDateTime now = OffsetDateTime.now();
        OrganizationInvitationEntity inv = new OrganizationInvitationEntity();
        inv.setId(UUID.randomUUID());
        inv.setOrganizationId(orgId);
        inv.setEmail(inviteEmail);
        inv.setRoleId(role.getId());
        inv.setTokenHash(TokenHashUtil.sha256Hex(rawToken));
        inv.setInvitedByUserId(actorUserId);
        inv.setStatus("PENDING");
        inv.setCreatedAt(now);
        inv.setExpiresAt(now.plusDays(7));
        invitationRepository.save(inv);

        auditService.record(
                orgId,
                actorUserId,
                actorEmail,
                "MEMBER_INVITED",
                "INVITATION",
                inv.getId().toString(),
                ipAddress,
                Map.of("inviteeEmail", inviteEmail, "roleCode", role.getCode())
        );

        String inviterName = userRepository.findById(actorUserId).map(UserEntity::getFullName).orElse(actorEmail);
        return new OrganizationDtos.InvitationResponse(
                inv.getId(),
                inv.getEmail(),
                role.getId(),
                role.getCode(),
                role.getName(),
                inv.getStatus(),
                inviterName,
                inv.getExpiresAt(),
                inv.getCreatedAt(),
                exposeDevTokens ? rawToken : null
        );
    }

    @Transactional
    public void revokeInvitation(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            UUID invitationId,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "member:invite");
        OrganizationInvitationEntity inv = invitationRepository.findByIdAndOrganizationId(invitationId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Invitation not found"));
        if (!"PENDING".equals(inv.getStatus())) {
            throw new DomainException(ErrorCode.RESOURCE_CONFLICT, "Only pending invitations can be revoked");
        }
        inv.setStatus("REVOKED");
        invitationRepository.save(inv);

        auditService.record(
                orgId,
                actorUserId,
                actorEmail,
                "INVITATION_REVOKED",
                "INVITATION",
                inv.getId().toString(),
                ipAddress,
                Map.of("inviteeEmail", inv.getEmail())
        );
    }

    @Transactional
    public IdentityDtos.AuthUserResponse acceptInvitation(
            UUID actorUserId,
            UUID sessionId,
            String actorEmail,
            String rawToken,
            String ipAddress,
            HttpServletResponse response
    ) {
        String tokenHash = TokenHashUtil.sha256Hex(rawToken.trim());
        OrganizationInvitationEntity inv = invitationRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new DomainException(ErrorCode.TOKEN_INVALID_OR_EXPIRED, "Invitation token is invalid"));

        OffsetDateTime now = OffsetDateTime.now();
        if (!"PENDING".equals(inv.getStatus()) || inv.getExpiresAt().isBefore(now)) {
            throw new DomainException(ErrorCode.TOKEN_INVALID_OR_EXPIRED, "Invitation has expired or is no longer active");
        }
        if (!inv.getEmail().equalsIgnoreCase(actorEmail)) {
            throw new DomainException(
                    ErrorCode.PERMISSION_DENIED,
                    "This invitation was issued for " + inv.getEmail() + ". Sign in with that account to accept."
            );
        }

        if (!membershipRepository.existsByOrganizationIdAndUserIdAndStatus(inv.getOrganizationId(), actorUserId, "ACTIVE")) {
            OrganizationMembershipEntity membership = new OrganizationMembershipEntity();
            membership.setId(UUID.randomUUID());
            membership.setOrganizationId(inv.getOrganizationId());
            membership.setUserId(actorUserId);
            membership.setRoleId(inv.getRoleId());
            membership.setStatus("ACTIVE");
            membership.setJoinedAt(now);
            membershipRepository.save(membership);
        }

        inv.setStatus("ACCEPTED");
        inv.setAcceptedAt(now);
        invitationRepository.save(inv);

        auditService.record(
                inv.getOrganizationId(),
                actorUserId,
                actorEmail,
                "INVITATION_ACCEPTED",
                "INVITATION",
                inv.getId().toString(),
                ipAddress,
                Map.of("organizationId", inv.getOrganizationId().toString())
        );

        return authService.switchActiveOrganization(actorUserId, sessionId, inv.getOrganizationId(), ipAddress, response);
    }

    @Transactional(readOnly = true)
    public OrganizationDtos.DashboardResponse getDashboard(UUID actorUserId, UUID orgId) {
        tenantAuth.requirePermission(actorUserId, orgId, "org:read");
        OrganizationEntity org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Organization not found"));
        long members = membershipRepository.countByOrganizationIdAndStatus(orgId, "ACTIVE");
        long pendingInvites = invitationRepository.countByOrganizationIdAndStatus(orgId, "PENDING");
        long teams = teamRepository.countByOrganizationId(orgId);
        long branches = branchRepository.countByOrganizationId(orgId);
        var recentAudit = auditService.recentByOrganization(orgId);
        return new OrganizationDtos.DashboardResponse(
                org.getId(),
                org.getName(),
                members,
                pendingInvites,
                teams,
                branches,
                recentAudit
        );
    }

    private RoleEntity resolveOrgRole(UUID orgId, UUID roleId) {
        RoleEntity role = roleRepository.findById(roleId)
                .orElseThrow(() -> new DomainException(ErrorCode.VALIDATION_FAILED, "Selected role does not exist"));
        boolean allowed = "ORGANIZATION".equals(role.getScope())
                && (role.getOrganizationId() == null || role.getOrganizationId().equals(orgId));
        if (!allowed) {
            throw new DomainException(ErrorCode.TENANT_ACCESS_DENIED, "Role does not belong to this organization");
        }
        return role;
    }

    private OrganizationDtos.OrganizationResponse toOrgResponse(OrganizationEntity org, String cityName) {
        return new OrganizationDtos.OrganizationResponse(
                org.getId(),
                org.getName(),
                org.getSlug(),
                org.getOrgType(),
                org.getGstin(),
                org.getPan(),
                org.getStatus(),
                org.getPrimaryCityId(),
                cityName,
                org.getVersion(),
                org.getCreatedAt()
        );
    }

    private String generateUniqueSlug(String name) {
        String base = name.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        if (base.isBlank()) base = "org";
        String candidate = base;
        int suffix = 1;
        while (organizationRepository.existsBySlug(candidate)) {
            candidate = base + "-" + (++suffix);
        }
        return candidate;
    }

    private String normalizeBlank(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
