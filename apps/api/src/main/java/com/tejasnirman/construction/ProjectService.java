package com.tejasnirman.construction;

import com.tejasnirman.audit.AuditService;
import com.tejasnirman.authorization.TenantAuthorizationService;
import com.tejasnirman.identity.UserEntity;
import com.tejasnirman.identity.UserRepository;
import com.tejasnirman.organization.CityEntity;
import com.tejasnirman.organization.CityRepository;
import com.tejasnirman.organization.OrganizationEntity;
import com.tejasnirman.organization.OrganizationRepository;
import com.tejasnirman.purchaseorder.PurchaseOrderEntity;
import com.tejasnirman.purchaseorder.PurchaseOrderRepository;
import com.tejasnirman.shared.DomainException;
import com.tejasnirman.shared.ErrorCode;
import jakarta.validation.constraints.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ProjectService {
    private static final Set<String> ALLOWED_PROJECT_ROLES = Set.of(
            "PROJECT_DIRECTOR", "ARCHITECT", "STRUCTURAL_ENGINEER",
            "QUANTITY_SURVEYOR", "CONTRACTOR", "SITE_ENGINEER", "VIEWER"
    );

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final UserRepository userRepository;
    private final CityRepository cityRepository;
    private final OrganizationRepository organizationRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final TenantAuthorizationService tenantAuth;
    private final AuditService auditService;

    public ProjectService(
            ProjectRepository projectRepository,
            ProjectMemberRepository projectMemberRepository,
            UserRepository userRepository,
            CityRepository cityRepository,
            OrganizationRepository organizationRepository,
            PurchaseOrderRepository purchaseOrderRepository,
            TenantAuthorizationService tenantAuth,
            AuditService auditService
    ) {
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.userRepository = userRepository;
        this.cityRepository = cityRepository;
        this.organizationRepository = organizationRepository;
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.tenantAuth = tenantAuth;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<ProjectView> listProjects(UUID actorUserId, UUID orgId) {
        tenantAuth.requirePermission(actorUserId, orgId, "project:read");
        Map<UUID, String> cities = cityRepository.findAll().stream()
                .collect(Collectors.toMap(CityEntity::getId, CityEntity::getName));
        return projectRepository.findByOrganizationIdOrderByCreatedAtDesc(orgId).stream()
                .map(p -> toView(p, cities.getOrDefault(p.getCityId(), "City")))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CustomerProjectProgressView> listCustomerProjects(UUID customerUserId) {
        List<ProjectEntity> projects = projectRepository.findByCustomerUserIdOrderByCreatedAtDesc(customerUserId);
        if (projects.isEmpty()) {
            return List.of();
        }
        Map<UUID, String> cities = cityRepository.findAll().stream()
                .collect(Collectors.toMap(CityEntity::getId, CityEntity::getName));
        Map<UUID, String> orgNames = organizationRepository.findAllById(
                        projects.stream().map(ProjectEntity::getOrganizationId).collect(Collectors.toSet()))
                .stream()
                .collect(Collectors.toMap(OrganizationEntity::getId, OrganizationEntity::getName));

        return projects.stream()
                .map(p -> {
                    List<PurchaseOrderEntity> pos = purchaseOrderRepository.findByOrganizationIdAndProjectIdOrderByCreatedAtDesc(
                            p.getOrganizationId(), p.getId());
                    int poCount = pos.size();
                    int deliveredCount = (int) pos.stream()
                            .filter(po -> "COMPLETED".equals(po.getStatus()) || "PARTIALLY_DELIVERED".equals(po.getStatus()))
                            .count();
                    BigDecimal committedSpend = pos.stream()
                            .map(PurchaseOrderEntity::getTotalAmount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return new CustomerProjectProgressView(
                            p.getId(),
                            p.getOrganizationId(),
                            orgNames.getOrDefault(p.getOrganizationId(), "Builder Organization"),
                            p.getCode(),
                            p.getName(),
                            p.getCityId(),
                            cities.getOrDefault(p.getCityId(), "City"),
                            p.getSiteAddress(),
                            p.getStatus(),
                            p.getTotalBudget(),
                            p.getActualSpend(),
                            committedSpend,
                            poCount,
                            deliveredCount,
                            p.getSourceEnquiryId(),
                            p.getCreatedAt(),
                            p.getUpdatedAt()
                    );
                })
                .toList();
    }

    @Transactional
    public ProjectView createProject(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            CreateProjectRequest req,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "project:manage");
        String code = req.code().trim().toUpperCase();
        if (projectRepository.existsByOrganizationIdAndCodeIgnoreCase(orgId, code)) {
            throw new DomainException(ErrorCode.RESOURCE_CONFLICT, "Project code already exists: " + code);
        }
        CityEntity city = cityRepository.findById(req.cityId())
                .orElseThrow(() -> new DomainException(ErrorCode.VALIDATION_FAILED, "Invalid city"));

        OffsetDateTime now = OffsetDateTime.now();
        ProjectEntity project = new ProjectEntity();
        project.setId(UUID.randomUUID());
        project.setOrganizationId(orgId);
        project.setCode(code);
        project.setName(req.name().trim());
        project.setCityId(city.getId());
        project.setSiteAddress(req.siteAddress().trim());
        project.setStatus("ACTIVE");
        project.setTotalBudget(req.totalBudget());
        project.setActualSpend(BigDecimal.ZERO);
        project.setCustomerUserId(req.customerUserId());
        project.setSourceEnquiryId(req.sourceEnquiryId());
        project.setCreatedAt(now);
        project.setUpdatedAt(now);
        projectRepository.save(project);

        auditService.record(
                orgId, actorUserId, actorEmail, "PROJECT_CREATED", "PROJECT", project.getId().toString(),
                ipAddress, Map.of("code", code, "name", project.getName(), "budget", req.totalBudget())
        );
        return toView(project, city.getName());
    }

    private ProjectView toView(ProjectEntity p, String cityName) {
        return new ProjectView(
                p.getId(),
                p.getOrganizationId(),
                p.getCode(),
                p.getName(),
                p.getCityId(),
                cityName,
                p.getSiteAddress(),
                p.getStatus(),
                p.getTotalBudget(),
                p.getActualSpend(),
                p.getCustomerUserId(),
                p.getSourceEnquiryId(),
                p.getCreatedAt()
        );
    }

    public record CreateProjectRequest(
            @NotBlank @Size(min = 2, max = 40) String code,
            @NotBlank @Size(min = 2, max = 180) String name,
            @NotNull UUID cityId,
            @NotBlank @Size(min = 4, max = 250) String siteAddress,
            @NotNull @DecimalMin("0.00") BigDecimal totalBudget,
            UUID customerUserId,
            UUID sourceEnquiryId
    ) {}

    public record ProjectView(
            UUID id,
            UUID organizationId,
            String code,
            String name,
            UUID cityId,
            String cityName,
            String siteAddress,
            String status,
            BigDecimal totalBudget,
            BigDecimal actualSpend,
            UUID customerUserId,
            UUID sourceEnquiryId,
            OffsetDateTime createdAt
    ) {}

    public record CustomerProjectProgressView(
            UUID id,
            UUID organizationId,
            String builderOrganizationName,
            String code,
            String name,
            UUID cityId,
            String cityName,
            String siteAddress,
            String status,
            BigDecimal totalBudget,
            BigDecimal actualSpend,
            BigDecimal committedPoSpend,
            int purchaseOrderCount,
            int deliveredOrderCount,
            UUID sourceEnquiryId,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt
    ) {}

    public record AssignProjectMemberRequest(
            @NotBlank @Email String userEmail,
            @NotBlank String projectRole
    ) {}

    public record ProjectMemberView(
            UUID id,
            UUID projectId,
            UUID userId,
            String userFullName,
            String userEmail,
            String projectRole,
            String status,
            OffsetDateTime createdAt
    ) {}

    @Transactional(readOnly = true)
    public List<ProjectMemberView> listProjectMembers(UUID actorUserId, UUID orgId, UUID projectId) {
        tenantAuth.requirePermission(actorUserId, orgId, "project:read");
        projectRepository.findByIdAndOrganizationId(projectId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Project not found in organization"));
        List<ProjectMemberEntity> members = projectMemberRepository
                .findByProjectIdAndOrganizationIdAndStatusOrderByCreatedAtAsc(projectId, orgId, "ACTIVE");
        if (members.isEmpty()) {
            return List.of();
        }
        Map<UUID, UserEntity> users = userRepository
                .findAllById(members.stream().map(ProjectMemberEntity::getUserId).collect(Collectors.toSet()))
                .stream()
                .collect(Collectors.toMap(UserEntity::getId, u -> u));
        return members.stream().map(m -> toMemberView(m, users.get(m.getUserId()))).toList();
    }

    @Transactional
    public ProjectMemberView assignProjectMember(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            UUID projectId,
            AssignProjectMemberRequest req,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "project:manage");
        projectRepository.findByIdAndOrganizationId(projectId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Project not found in organization"));
        String role = req.projectRole().trim().toUpperCase();
        if (!ALLOWED_PROJECT_ROLES.contains(role)) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Unsupported project role: " + role);
        }
        UserEntity target = userRepository.findByEmailIgnoreCase(req.userEmail().trim())
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "No registered user found with email " + req.userEmail()));
        if (!"ACTIVE".equals(target.getStatus())) {
            throw new DomainException(ErrorCode.INVALID_WORKFLOW_STATE, "Target user account is not active");
        }

        ProjectMemberEntity member = projectMemberRepository
                .findByProjectIdAndOrganizationIdAndUserId(projectId, orgId, target.getId())
                .orElseGet(() -> {
                    ProjectMemberEntity m = new ProjectMemberEntity();
                    m.setId(UUID.randomUUID());
                    m.setOrganizationId(orgId);
                    m.setProjectId(projectId);
                    m.setUserId(target.getId());
                    m.setCreatedAt(OffsetDateTime.now());
                    return m;
                });
        member.setProjectRole(role);
        member.setAssignedByUserId(actorUserId);
        member.setStatus("ACTIVE");
        projectMemberRepository.save(member);

        auditService.record(
                orgId, actorUserId, actorEmail, "PROJECT_MEMBER_ASSIGNED", "PROJECT_MEMBER", member.getId().toString(),
                ipAddress, Map.of("projectId", projectId.toString(), "userEmail", target.getEmail(), "projectRole", role)
        );
        return toMemberView(member, target);
    }

    @Transactional
    public void removeProjectMember(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            UUID projectId,
            UUID memberId,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "project:manage");
        ProjectMemberEntity member = projectMemberRepository.findByIdAndProjectIdAndOrganizationId(memberId, projectId, orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Project member not found"));
        member.setStatus("REVOKED");
        projectMemberRepository.save(member);
        auditService.record(
                orgId, actorUserId, actorEmail, "PROJECT_MEMBER_REVOKED", "PROJECT_MEMBER", member.getId().toString(),
                ipAddress, Map.of("projectId", projectId.toString(), "userId", member.getUserId().toString())
        );
    }

    private ProjectMemberView toMemberView(ProjectMemberEntity m, UserEntity u) {
        return new ProjectMemberView(
                m.getId(), m.getProjectId(), m.getUserId(),
                u != null ? u.getFullName() : "Member",
                u != null ? u.getEmail() : "",
                m.getProjectRole(), m.getStatus(), m.getCreatedAt()
        );
    }
}
