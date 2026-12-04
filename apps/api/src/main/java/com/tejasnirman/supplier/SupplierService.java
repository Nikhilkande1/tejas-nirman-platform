package com.tejasnirman.supplier;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tejasnirman.audit.AuditService;
import com.tejasnirman.authorization.PlatformAuthorizationService;
import com.tejasnirman.authorization.TenantAuthorizationService;
import com.tejasnirman.document.FileEntity;
import com.tejasnirman.document.FileRepository;
import com.tejasnirman.identity.UserEntity;
import com.tejasnirman.identity.UserRepository;
import com.tejasnirman.notification.NotificationService;
import com.tejasnirman.organization.CityEntity;
import com.tejasnirman.organization.CityRepository;
import com.tejasnirman.organization.OrganizationMembershipEntity;
import com.tejasnirman.organization.OrganizationMembershipRepository;
import com.tejasnirman.shared.DomainException;
import com.tejasnirman.shared.ErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SupplierService {
    private final SupplierProfileRepository profileRepository;
    private final SupplierApplicationRepository applicationRepository;
    private final SupplierDocumentRepository documentRepository;
    private final SupplierReviewRepository reviewRepository;
    private final FileRepository fileRepository;
    private final CityRepository cityRepository;
    private final UserRepository userRepository;
    private final OrganizationMembershipRepository membershipRepository;
    private final TenantAuthorizationService tenantAuth;
    private final PlatformAuthorizationService platformAuth;
    private final NotificationService notificationService;
    private final AuditService auditService;
    private final ObjectMapper objectMapper;

    public SupplierService(
            SupplierProfileRepository profileRepository,
            SupplierApplicationRepository applicationRepository,
            SupplierDocumentRepository documentRepository,
            SupplierReviewRepository reviewRepository,
            FileRepository fileRepository,
            CityRepository cityRepository,
            UserRepository userRepository,
            OrganizationMembershipRepository membershipRepository,
            TenantAuthorizationService tenantAuth,
            PlatformAuthorizationService platformAuth,
            NotificationService notificationService,
            AuditService auditService,
            ObjectMapper objectMapper
    ) {
        this.profileRepository = profileRepository;
        this.applicationRepository = applicationRepository;
        this.documentRepository = documentRepository;
        this.reviewRepository = reviewRepository;
        this.fileRepository = fileRepository;
        this.cityRepository = cityRepository;
        this.userRepository = userRepository;
        this.membershipRepository = membershipRepository;
        this.tenantAuth = tenantAuth;
        this.platformAuth = platformAuth;
        this.notificationService = notificationService;
        this.auditService = auditService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public SupplierDtos.SupplierDetailView upsertProfile(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            SupplierDtos.UpsertSupplierProfileRequest req,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "org:update");
        CityEntity city = cityRepository.findById(req.primaryCityId())
                .orElseThrow(() -> new DomainException(ErrorCode.VALIDATION_FAILED, "Selected city does not exist"));

        OffsetDateTime now = OffsetDateTime.now();
        SupplierProfileEntity profile = profileRepository.findByOrganizationId(orgId).orElse(null);
        boolean created = profile == null;
        if (profile == null) {
            profile = new SupplierProfileEntity();
            profile.setId(UUID.randomUUID());
            profile.setOrganizationId(orgId);
            profile.setOnboardingStatus("DRAFT");
            profile.setCreatedAt(now);
        } else if ("SUBMITTED".equals(profile.getOnboardingStatus()) || "UNDER_REVIEW".equals(profile.getOnboardingStatus())) {
            throw new DomainException(
                    ErrorCode.INVALID_WORKFLOW_STATE,
                    "Supplier application is currently under review and cannot be edited until a review decision is issued"
            );
        }

        profile.setLegalName(req.legalName().trim());
        profile.setTradeName(normalizeBlank(req.tradeName()));
        profile.setGstin(normalizeBlank(req.gstin()));
        profile.setPan(normalizeBlank(req.pan()));
        profile.setPrimaryCityId(city.getId());
        profile.setContactEmail(req.contactEmail().trim().toLowerCase());
        profile.setContactPhone(normalizeBlank(req.contactPhone()));
        profile.setDescription(normalizeBlank(req.description()));
        profile.setUpdatedAt(now);
        profileRepository.save(profile);

        auditService.record(
                orgId,
                actorUserId,
                actorEmail,
                created ? "SUPPLIER_PROFILE_CREATED" : "SUPPLIER_PROFILE_UPDATED",
                "SUPPLIER_PROFILE",
                profile.getId().toString(),
                ipAddress,
                Map.of("legalName", profile.getLegalName(), "status", profile.getOnboardingStatus())
        );

        return buildDetail(profile);
    }

    @Transactional
    public SupplierDtos.SupplierDocumentView attachDocument(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            SupplierDtos.AttachSupplierDocumentRequest req,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "org:update");
        SupplierProfileEntity profile = profileRepository.findByOrganizationId(orgId)
                .orElseThrow(() -> new DomainException(
                        ErrorCode.RESOURCE_NOT_FOUND,
                        "Create your supplier profile draft before uploading documents"
                ));

        if (!Set.of("DRAFT", "CORRECTIONS_REQUIRED", "APPROVED").contains(profile.getOnboardingStatus())) {
            throw new DomainException(
                    ErrorCode.INVALID_WORKFLOW_STATE,
                    "Documents cannot be attached while application is " + profile.getOnboardingStatus()
            );
        }

        FileEntity file = fileRepository.findById(req.fileId())
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Uploaded file not found"));
        if (file.getOrganizationId() != null && !file.getOrganizationId().equals(orgId)) {
            throw new DomainException(ErrorCode.TENANT_ACCESS_DENIED, "File does not belong to this organization");
        }

        SupplierDocumentEntity doc = new SupplierDocumentEntity();
        doc.setId(UUID.randomUUID());
        doc.setSupplierProfileId(profile.getId());
        doc.setDocumentType(req.documentType());
        doc.setFileId(file.getId());
        doc.setVerificationStatus("PENDING");
        doc.setUploadedAt(OffsetDateTime.now());
        documentRepository.save(doc);

        auditService.record(
                orgId,
                actorUserId,
                actorEmail,
                "SUPPLIER_DOCUMENT_ATTACHED",
                "SUPPLIER_DOCUMENT",
                doc.getId().toString(),
                ipAddress,
                Map.of("documentType", req.documentType(), "fileId", file.getId().toString())
        );

        return new SupplierDtos.SupplierDocumentView(
                doc.getId(),
                doc.getDocumentType(),
                file.getId(),
                file.getOriginalFilename(),
                file.getContentType(),
                file.getByteSize(),
                doc.getVerificationStatus(),
                doc.getReviewerNote(),
                doc.getUploadedAt()
        );
    }

    @Transactional
    public SupplierDtos.SupplierDetailView submitApplication(
            UUID actorUserId,
            String actorEmail,
            UUID orgId,
            SupplierDtos.SubmitApplicationRequest req,
            String ipAddress
    ) {
        tenantAuth.requirePermission(actorUserId, orgId, "org:update");
        SupplierProfileEntity profile = profileRepository.findByOrganizationId(orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Supplier profile draft not found"));

        if (!Set.of("DRAFT", "CORRECTIONS_REQUIRED").contains(profile.getOnboardingStatus())) {
            throw new DomainException(
                    ErrorCode.INVALID_WORKFLOW_STATE,
                    "Only DRAFT or CORRECTIONS_REQUIRED applications can be submitted"
            );
        }

        List<SupplierDocumentEntity> docs = documentRepository.findBySupplierProfileIdOrderByUploadedAtDesc(profile.getId());
        if (docs.isEmpty()) {
            throw new DomainException(
                    ErrorCode.VALIDATION_FAILED,
                    "Upload at least one business verification document before submitting"
            );
        }

        int nextVersion = applicationRepository.findTopBySupplierProfileIdOrderByVersionNumDesc(profile.getId())
                .map(a -> a.getVersionNum() + 1)
                .orElse(1);

        OffsetDateTime now = OffsetDateTime.now();
        SupplierApplicationEntity app = new SupplierApplicationEntity();
        app.setId(UUID.randomUUID());
        app.setSupplierProfileId(profile.getId());
        app.setVersionNum(nextVersion);
        app.setStatus("SUBMITTED");
        app.setSubmittedByUserId(actorUserId);
        app.setSubmittedAt(now);
        app.setSummaryNotes(req != null ? normalizeBlank(req.summaryNotes()) : null);
        app.setCreatedAt(now);
        applicationRepository.save(app);

        for (SupplierDocumentEntity d : docs) {
            if (d.getSupplierApplicationId() == null) {
                d.setSupplierApplicationId(app.getId());
                documentRepository.save(d);
            }
        }

        profile.setOnboardingStatus("SUBMITTED");
        profile.setUpdatedAt(now);
        profileRepository.save(profile);

        auditService.record(
                orgId,
                actorUserId,
                actorEmail,
                "SUPPLIER_APPLICATION_SUBMITTED",
                "SUPPLIER_APPLICATION",
                app.getId().toString(),
                ipAddress,
                Map.of("version", nextVersion, "documentCount", docs.size())
        );

        return buildDetail(profile);
    }

    @Transactional(readOnly = true)
    public SupplierDtos.SupplierDetailView getMySupplierDetail(UUID actorUserId, UUID orgId) {
        tenantAuth.requirePermission(actorUserId, orgId, "org:read");
        SupplierProfileEntity profile = profileRepository.findByOrganizationId(orgId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Supplier profile not created yet"));
        return buildDetail(profile);
    }

    @Transactional(readOnly = true)
    public SupplierProfileEntity requireApprovedSupplierForOrg(UUID actorUserId, UUID orgId) {
        tenantAuth.requireMembership(actorUserId, orgId);
        SupplierProfileEntity profile = profileRepository.findByOrganizationId(orgId)
                .orElseThrow(() -> new DomainException(
                        ErrorCode.SUPPLIER_NOT_APPROVED,
                        "Organization has not completed supplier onboarding"
                ));
        if (!"APPROVED".equals(profile.getOnboardingStatus())) {
            throw new DomainException(
                    ErrorCode.SUPPLIER_NOT_APPROVED,
                    "Supplier must be manually approved by platform administration (current status: "
                            + profile.getOnboardingStatus() + ")"
            );
        }
        return profile;
    }

    @Transactional(readOnly = true)
    public List<SupplierDtos.SupplierSummaryView> listApprovedSuppliers() {
        Map<UUID, String> cityNames = cityMap();
        return profileRepository.findByOnboardingStatusOrderByUpdatedAtDesc("APPROVED").stream()
                .map(p -> toSummary(p, cityNames))
                .toList();
    }

    // Platform Admin Review Operations
    @Transactional(readOnly = true)
    public List<SupplierDtos.SupplierSummaryView> listForAdminReview(UUID adminUserId, String statusFilter) {
        platformAuth.requirePlatformRole(adminUserId, "SUPPLIER_REVIEWER", "PLATFORM_SUPER_ADMIN");
        Map<UUID, String> cityNames = cityMap();
        List<SupplierProfileEntity> rows = (statusFilter == null || statusFilter.isBlank())
                ? profileRepository.findAllByOrderByUpdatedAtDesc()
                : profileRepository.findByOnboardingStatusOrderByUpdatedAtDesc(statusFilter.trim().toUpperCase());
        return rows.stream().map(p -> toSummary(p, cityNames)).toList();
    }

    @Transactional(readOnly = true)
    public SupplierDtos.SupplierDetailView getDetailForAdmin(UUID adminUserId, UUID supplierProfileId) {
        platformAuth.requirePlatformRole(adminUserId, "SUPPLIER_REVIEWER", "PLATFORM_SUPER_ADMIN");
        SupplierProfileEntity profile = profileRepository.findById(supplierProfileId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Supplier profile not found"));
        return buildDetail(profile);
    }

    @Transactional
    public SupplierDtos.SupplierDetailView claimReview(
            UUID reviewerUserId,
            String reviewerEmail,
            UUID supplierProfileId,
            String ipAddress
    ) {
        platformAuth.requirePlatformRole(reviewerUserId, "SUPPLIER_REVIEWER", "PLATFORM_SUPER_ADMIN");
        SupplierProfileEntity profile = profileRepository.findById(supplierProfileId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Supplier profile not found"));
        if (!"SUBMITTED".equals(profile.getOnboardingStatus())) {
            throw new DomainException(
                    ErrorCode.INVALID_WORKFLOW_STATE,
                    "Only SUBMITTED supplier applications can be claimed for review"
            );
        }
        profile.setOnboardingStatus("UNDER_REVIEW");
        profile.setUpdatedAt(OffsetDateTime.now());
        profileRepository.save(profile);

        applicationRepository.findTopBySupplierProfileIdOrderByVersionNumDesc(profile.getId()).ifPresent(app -> {
            app.setStatus("UNDER_REVIEW");
            applicationRepository.save(app);
        });

        auditService.record(
                profile.getOrganizationId(),
                reviewerUserId,
                reviewerEmail,
                "SUPPLIER_REVIEW_CLAIMED",
                "SUPPLIER_PROFILE",
                profile.getId().toString(),
                ipAddress,
                Map.of()
        );
        return buildDetail(profile);
    }

    @Transactional
    public SupplierDtos.SupplierDetailView submitReviewDecision(
            UUID reviewerUserId,
            String reviewerEmail,
            UUID supplierProfileId,
            SupplierDtos.ReviewDecisionRequest req,
            String ipAddress
    ) {
        platformAuth.requirePlatformRole(reviewerUserId, "SUPPLIER_REVIEWER", "PLATFORM_SUPER_ADMIN");
        SupplierProfileEntity profile = profileRepository.findById(supplierProfileId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Supplier profile not found"));

        if (!Set.of("SUBMITTED", "UNDER_REVIEW").contains(profile.getOnboardingStatus())) {
            throw new DomainException(
                    ErrorCode.INVALID_WORKFLOW_STATE,
                    "Application must be SUBMITTED or UNDER_REVIEW to record a review decision"
            );
        }

        SupplierApplicationEntity latestApp = applicationRepository
                .findTopBySupplierProfileIdOrderByVersionNumDesc(profile.getId())
                .orElseThrow(() -> new DomainException(
                        ErrorCode.INVALID_WORKFLOW_STATE,
                        "No submitted supplier application found"
                ));

        if ("APPROVE".equals(req.decision())) {
            SupplierDtos.ReviewChecklist c = req.checklist();
            if (!(c.gstinVerified() && c.panVerified() && c.addressVerified() && c.documentsLegible())) {
                throw new DomainException(
                        ErrorCode.VALIDATION_FAILED,
                        "GSTIN, PAN, address, and document legibility checklist items must all be verified before approval"
                );
            }
        } else if (req.comments() == null || req.comments().isBlank()) {
            throw new DomainException(
                    ErrorCode.VALIDATION_FAILED,
                    "Reviewer comments are required when requesting corrections or rejecting an application"
            );
        }

        if (req.documentNotes() != null) {
            Map<UUID, SupplierDocumentEntity> docMap = documentRepository
                    .findBySupplierProfileIdOrderByUploadedAtDesc(profile.getId())
                    .stream()
                    .collect(Collectors.toMap(SupplierDocumentEntity::getId, d -> d));
            for (SupplierDtos.DocumentReviewNote note : req.documentNotes()) {
                SupplierDocumentEntity doc = docMap.get(note.documentId());
                if (doc != null) {
                    doc.setVerificationStatus(note.verificationStatus());
                    doc.setReviewerNote(normalizeBlank(note.note()));
                    documentRepository.save(doc);
                }
            }
        }

        OffsetDateTime now = OffsetDateTime.now();
        String newStatus = switch (req.decision()) {
            case "APPROVE" -> "APPROVED";
            case "REQUEST_CORRECTIONS" -> "CORRECTIONS_REQUIRED";
            case "REJECT" -> "REJECTED";
            default -> throw new DomainException(ErrorCode.VALIDATION_FAILED, "Unsupported decision");
        };

        SupplierReviewEntity review = new SupplierReviewEntity();
        review.setId(UUID.randomUUID());
        review.setSupplierApplicationId(latestApp.getId());
        review.setSupplierProfileId(profile.getId());
        review.setReviewerUserId(reviewerUserId);
        review.setDecision(req.decision());
        review.setChecklistJson(serializeChecklist(req.checklist()));
        review.setComments(normalizeBlank(req.comments()));
        review.setDecidedAt(now);
        reviewRepository.save(review);

        latestApp.setStatus(newStatus);
        applicationRepository.save(latestApp);

        profile.setOnboardingStatus(newStatus);
        profile.setUpdatedAt(now);
        if ("APPROVED".equals(newStatus)) {
            profile.setApprovedAt(now);
            profile.setApprovedByUserId(reviewerUserId);
        }
        profileRepository.save(profile);

        auditService.record(
                profile.getOrganizationId(),
                reviewerUserId,
                reviewerEmail,
                "SUPPLIER_REVIEW_DECIDED",
                "SUPPLIER_PROFILE",
                profile.getId().toString(),
                ipAddress,
                Map.of("decision", req.decision(), "newStatus", newStatus)
        );

        List<OrganizationMembershipEntity> members = membershipRepository
                .findByOrganizationIdAndStatusOrderByJoinedAtAsc(profile.getOrganizationId(), "ACTIVE");
        for (OrganizationMembershipEntity member : members) {
            notificationService.notifyInApp(
                    member.getUserId(),
                    profile.getOrganizationId(),
                    "Supplier Application Update: " + newStatus,
                    req.comments() != null && !req.comments().isBlank()
                            ? req.comments()
                            : "Your supplier onboarding application status is now " + newStatus,
                    "/supplier/onboarding"
            );
        }

        return buildDetail(profile);
    }

    private SupplierDtos.SupplierDetailView buildDetail(SupplierProfileEntity profile) {
        Map<UUID, String> cityNames = cityMap();
        List<SupplierDocumentEntity> docs = documentRepository.findBySupplierProfileIdOrderByUploadedAtDesc(profile.getId());
        Map<UUID, FileEntity> files = fileRepository
                .findAllById(docs.stream().map(SupplierDocumentEntity::getFileId).toList())
                .stream()
                .collect(Collectors.toMap(FileEntity::getId, f -> f));

        List<SupplierDtos.SupplierDocumentView> docViews = docs.stream().map(d -> {
            FileEntity f = files.get(d.getFileId());
            return new SupplierDtos.SupplierDocumentView(
                    d.getId(),
                    d.getDocumentType(),
                    d.getFileId(),
                    f != null ? f.getOriginalFilename() : "document",
                    f != null ? f.getContentType() : "application/octet-stream",
                    f != null ? f.getByteSize() : 0L,
                    d.getVerificationStatus(),
                    d.getReviewerNote(),
                    d.getUploadedAt()
            );
        }).toList();

        List<SupplierDtos.SupplierApplicationView> appViews = applicationRepository
                .findBySupplierProfileIdOrderByVersionNumDesc(profile.getId())
                .stream()
                .map(a -> new SupplierDtos.SupplierApplicationView(
                        a.getId(),
                        a.getVersionNum(),
                        a.getStatus(),
                        a.getSubmittedByUserId(),
                        a.getSubmittedAt(),
                        a.getSummaryNotes()
                ))
                .toList();

        List<SupplierReviewEntity> reviews = reviewRepository.findBySupplierProfileIdOrderByDecidedAtDesc(profile.getId());
        Map<UUID, String> reviewerEmails = userRepository
                .findAllById(reviews.stream().map(SupplierReviewEntity::getReviewerUserId).toList())
                .stream()
                .collect(Collectors.toMap(UserEntity::getId, UserEntity::getEmail));

        List<SupplierDtos.SupplierReviewView> reviewViews = reviews.stream().map(r -> new SupplierDtos.SupplierReviewView(
                r.getId(),
                r.getSupplierApplicationId(),
                r.getReviewerUserId(),
                reviewerEmails.getOrDefault(r.getReviewerUserId(), "reviewer"),
                r.getDecision(),
                r.getChecklistJson(),
                r.getComments(),
                r.getDecidedAt()
        )).toList();

        return new SupplierDtos.SupplierDetailView(
                toSummary(profile, cityNames),
                docViews,
                appViews,
                reviewViews
        );
    }

    private SupplierDtos.SupplierSummaryView toSummary(SupplierProfileEntity p, Map<UUID, String> cityNames) {
        return new SupplierDtos.SupplierSummaryView(
                p.getId(),
                p.getOrganizationId(),
                p.getLegalName(),
                p.getTradeName(),
                p.getGstin(),
                p.getPan(),
                p.getPrimaryCityId(),
                cityNames.getOrDefault(p.getPrimaryCityId(), "Unknown"),
                p.getContactEmail(),
                p.getContactPhone(),
                p.getDescription(),
                p.getOnboardingStatus(),
                p.getApprovedAt(),
                p.getUpdatedAt()
        );
    }

    private Map<UUID, String> cityMap() {
        return cityRepository.findAll().stream().collect(Collectors.toMap(CityEntity::getId, CityEntity::getName));
    }

    private String serializeChecklist(SupplierDtos.ReviewChecklist checklist) {
        try {
            return objectMapper.writeValueAsString(checklist);
        } catch (JsonProcessingException ex) {
            return "{}";
        }
    }

    private String normalizeBlank(String raw) {
        return raw == null || raw.isBlank() ? null : raw.trim();
    }
}
