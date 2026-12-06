package com.tejasnirman.enquiry;

import com.tejasnirman.audit.AuditService;
import com.tejasnirman.authorization.PlatformAuthorizationService;
import com.tejasnirman.authorization.TenantAuthorizationService;
import com.tejasnirman.construction.ProjectService;
import com.tejasnirman.organization.OrganizationRepository;
import com.tejasnirman.shared.DomainException;
import com.tejasnirman.shared.ErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class EnquiryService {
    private static final UUID PILOT_INTAKE_ORG_ID = UUID.fromString("91000000-0000-4000-8000-000000000001");
    private static final Set<String> VALID_TYPES = Set.of(
            "B2B_PROCUREMENT",
            "DESIGN_3D_CONSULTATION",
            "SUPPLIER_PARTNERSHIP",
            "CONSTRUCTION_EXECUTION",
            "GENERAL_ENQUIRY"
    );

    private final EnquiryRepository enquiryRepository;
    private final OrganizationRepository organizationRepository;
    private final ProjectService projectService;
    private final TenantAuthorizationService tenantAuth;
    private final PlatformAuthorizationService platformAuth;
    private final AuditService auditService;

    public EnquiryService(
            EnquiryRepository enquiryRepository,
            OrganizationRepository organizationRepository,
            ProjectService projectService,
            TenantAuthorizationService tenantAuth,
            PlatformAuthorizationService platformAuth,
            AuditService auditService
    ) {
        this.enquiryRepository = enquiryRepository;
        this.organizationRepository = organizationRepository;
        this.projectService = projectService;
        this.tenantAuth = tenantAuth;
        this.platformAuth = platformAuth;
        this.auditService = auditService;
    }

    @Transactional
    public EnquiryDtos.EnquiryView submitPublicEnquiry(UUID requesterUserId, EnquiryDtos.CreateEnquiryRequest req) {
        String type = req.enquiryType().trim().toUpperCase();
        if (!VALID_TYPES.contains(type)) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Unsupported enquiry type: " + type);
        }
        if (req.targetOrganizationId() != null && !organizationRepository.existsById(req.targetOrganizationId())) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Target builder organization does not exist");
        }

        OffsetDateTime now = OffsetDateTime.now();
        EnquiryEntity entity = new EnquiryEntity();
        entity.setId(UUID.randomUUID());
        entity.setReferenceCode("ENQ-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        entity.setFullName(req.fullName().trim());
        entity.setCompanyName(blankToNull(req.companyName()));
        entity.setEmail(req.email().trim().toLowerCase());
        entity.setPhone(req.phone().trim());
        entity.setCityName(req.cityName().trim());
        entity.setEnquiryType(type);
        entity.setPlotSizeSqft(blankToNull(req.plotSizeSqft()));
        entity.setBudgetRange(blankToNull(req.budgetRange()));
        entity.setRequirementsText(req.requirementsText().trim());
        entity.setPreferredContactWindow(blankToNull(req.preferredContactWindow()));
        entity.setStatus("NEW");
        entity.setRequesterUserId(requesterUserId);
        entity.setAssignedOrganizationId(req.targetOrganizationId());
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        enquiryRepository.save(entity);
        return toView(entity);
    }

    @Transactional(readOnly = true)
    public List<EnquiryDtos.EnquiryView> listMyEnquiries(UUID requesterUserId) {
        return enquiryRepository.findByRequesterUserIdOrderByCreatedAtDesc(requesterUserId).stream()
                .map(this::toView)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EnquiryDtos.EnquiryView> listEnquiries(UUID actorUserId, UUID orgId) {
        tenantAuth.requirePermission(actorUserId, orgId, "org:read");
        List<EnquiryEntity> rows = canManageUnassignedPool(actorUserId, orgId)
                ? enquiryRepository.findByAssignedOrganizationIdOrAssignedOrganizationIdIsNullOrderByCreatedAtDesc(orgId)
                : enquiryRepository.findByAssignedOrganizationIdOrderByCreatedAtDesc(orgId);
        return rows.stream().map(this::toView).toList();
    }

    @Transactional
    public EnquiryDtos.EnquiryView updateEnquiryStatus(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            UUID enquiryId,
            EnquiryDtos.UpdateEnquiryStatusRequest req,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "org:update");
        EnquiryEntity entity = enquiryRepository.findById(enquiryId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Enquiry not found"));
        enforceOrgClaimOrOwnership(entity, actorUserId, orgId);

        if (entity.getAssignedOrganizationId() == null) {
            entity.setAssignedOrganizationId(orgId);
        }
        entity.setStatus(req.status().trim().toUpperCase());
        entity.setFollowUpNotes(blankToNull(req.followUpNotes()));
        entity.setUpdatedAt(OffsetDateTime.now());
        enquiryRepository.save(entity);

        auditService.record(
                orgId, actorUserId, actorEmail, "ENQUIRY_STATUS_UPDATED", "ENQUIRY", entity.getId().toString(),
                ipAddress, Map.of("referenceCode", entity.getReferenceCode(), "status", entity.getStatus())
        );
        return toView(entity);
    }

    @Transactional
    public EnquiryDtos.AcceptEnquiryAsProjectResponse acceptEnquiryAsProject(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            UUID enquiryId,
            EnquiryDtos.AcceptEnquiryAsProjectRequest req,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "project:manage");
        EnquiryEntity entity = enquiryRepository.findById(enquiryId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Enquiry not found"));
        enforceOrgClaimOrOwnership(entity, actorUserId, orgId);
        if (entity.getLinkedProjectId() != null) {
            throw new DomainException(ErrorCode.INVALID_WORKFLOW_STATE, "A construction project is already linked to this enquiry");
        }

        ProjectService.ProjectView createdProject = projectService.createProject(
                actorUserId,
                actorEmail,
                orgId,
                new ProjectService.CreateProjectRequest(
                        req.projectCode(),
                        req.projectName(),
                        req.cityId(),
                        req.siteAddress(),
                        req.totalBudget(),
                        entity.getRequesterUserId(),
                        entity.getId()
                ),
                ipAddress
        );

        entity.setAssignedOrganizationId(orgId);
        entity.setLinkedProjectId(createdProject.id());
        entity.setStatus("IN_PROGRESS");
        if (entity.getFollowUpNotes() == null || entity.getFollowUpNotes().isBlank()) {
            entity.setFollowUpNotes("Accepted by builder organization and initialized construction project " + createdProject.code());
        }
        entity.setUpdatedAt(OffsetDateTime.now());
        enquiryRepository.save(entity);

        auditService.record(
                orgId,
                actorUserId,
                actorEmail,
                "ENQUIRY_ACCEPTED_INTO_PROJECT",
                "ENQUIRY",
                entity.getId().toString(),
                ipAddress,
                Map.of("referenceCode", entity.getReferenceCode(), "projectId", createdProject.id().toString())
        );
        return new EnquiryDtos.AcceptEnquiryAsProjectResponse(toView(entity), createdProject);
    }

    private void enforceOrgClaimOrOwnership(EnquiryEntity entity, UUID actorUserId, UUID orgId) {
        if (entity.getAssignedOrganizationId() == null) {
            if (!canManageUnassignedPool(actorUserId, orgId)) {
                throw new DomainException(
                        ErrorCode.TENANT_ACCESS_DENIED,
                        "Unassigned marketplace enquiries can only be claimed by the platform intake desk or targeted directly to your organization"
                );
            }
            return;
        }
        if (!entity.getAssignedOrganizationId().equals(orgId)) {
            throw new DomainException(
                    ErrorCode.TENANT_ACCESS_DENIED,
                    "This customer requirement is already assigned to another organization"
            );
        }
    }

    private boolean canManageUnassignedPool(UUID actorUserId, UUID orgId) {
        return PILOT_INTAKE_ORG_ID.equals(orgId) || platformAuth.hasAnyRole(actorUserId, "PLATFORM_ADMIN", "PLATFORM_SUPER_ADMIN");
    }

    private EnquiryDtos.EnquiryView toView(EnquiryEntity e) {
        return new EnquiryDtos.EnquiryView(
                e.getId(), e.getReferenceCode(), e.getFullName(), e.getCompanyName(),
                e.getEmail(), e.getPhone(), e.getCityName(), e.getEnquiryType(),
                e.getPlotSizeSqft(), e.getBudgetRange(), e.getRequirementsText(),
                e.getPreferredContactWindow(), e.getStatus(), e.getFollowUpNotes(),
                e.getAssignedOrganizationId(), e.getLinkedProjectId(),
                e.getCreatedAt(), e.getUpdatedAt()
        );
    }

    private String blankToNull(String value) {
        if (value == null) return null;
        String t = value.trim();
        return t.isEmpty() ? null : t;
    }
}
