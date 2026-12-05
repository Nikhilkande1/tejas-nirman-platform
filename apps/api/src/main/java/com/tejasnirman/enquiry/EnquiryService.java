package com.tejasnirman.enquiry;

import com.tejasnirman.audit.AuditService;
import com.tejasnirman.authorization.TenantAuthorizationService;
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
    private static final Set<String> VALID_TYPES = Set.of(
            "B2B_PROCUREMENT",
            "DESIGN_3D_CONSULTATION",
            "SUPPLIER_PARTNERSHIP",
            "CONSTRUCTION_EXECUTION",
            "GENERAL_ENQUIRY"
    );

    private final EnquiryRepository enquiryRepository;
    private final TenantAuthorizationService tenantAuth;
    private final AuditService auditService;

    public EnquiryService(
            EnquiryRepository enquiryRepository,
            TenantAuthorizationService tenantAuth,
            AuditService auditService
    ) {
        this.enquiryRepository = enquiryRepository;
        this.tenantAuth = tenantAuth;
        this.auditService = auditService;
    }

    @Transactional
    public EnquiryDtos.EnquiryView submitPublicEnquiry(EnquiryDtos.CreateEnquiryRequest req) {
        String type = req.enquiryType().trim().toUpperCase();
        if (!VALID_TYPES.contains(type)) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Unsupported enquiry type: " + type);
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
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        enquiryRepository.save(entity);
        return toView(entity);
    }

    @Transactional(readOnly = true)
    public List<EnquiryDtos.EnquiryView> listEnquiries(UUID actorUserId, UUID orgId) {
        tenantAuth.requirePermission(actorUserId, orgId, "org:read");
        return enquiryRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toView)
                .toList();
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

    private EnquiryDtos.EnquiryView toView(EnquiryEntity e) {
        return new EnquiryDtos.EnquiryView(
                e.getId(), e.getReferenceCode(), e.getFullName(), e.getCompanyName(),
                e.getEmail(), e.getPhone(), e.getCityName(), e.getEnquiryType(),
                e.getPlotSizeSqft(), e.getBudgetRange(), e.getRequirementsText(),
                e.getPreferredContactWindow(), e.getStatus(), e.getFollowUpNotes(),
                e.getCreatedAt(), e.getUpdatedAt()
        );
    }

    private String blankToNull(String value) {
        if (value == null) return null;
        String t = value.trim();
        return t.isEmpty() ? null : t;
    }
}
