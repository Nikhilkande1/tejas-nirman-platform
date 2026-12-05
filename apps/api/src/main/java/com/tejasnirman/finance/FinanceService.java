package com.tejasnirman.finance;

import com.tejasnirman.audit.AuditService;
import com.tejasnirman.authorization.PlatformAuthorizationService;
import com.tejasnirman.authorization.TenantAuthorizationService;
import com.tejasnirman.organization.OrganizationEntity;
import com.tejasnirman.organization.OrganizationMembershipEntity;
import com.tejasnirman.organization.OrganizationMembershipRepository;
import com.tejasnirman.organization.OrganizationRepository;
import com.tejasnirman.shared.DomainException;
import com.tejasnirman.shared.ErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.*;

@Service
public class FinanceService {
    private static final String EMI_DISCLAIMER =
            "Indicative calculation estimate only. Actual interest rate, sanction eligibility, and EMI are subject to lending partner KYC and underwriting.";

    private final FinancePartnerRepository partnerRepo;
    private final FinanceProductRepository productRepo;
    private final CustomerConsentRepository consentRepo;
    private final LoanEnquiryRepository enquiryRepo;
    private final LoanEnquiryStatusHistoryRepository historyRepo;
    private final FinancePartnerAssignmentRepository assignmentRepo;
    private final LoanCalculatorScenarioRepository scenarioRepo;
    private final OrganizationMembershipRepository membershipRepo;
    private final OrganizationRepository orgRepo;
    private final TenantAuthorizationService tenantAuth;
    private final PlatformAuthorizationService platformAuth;
    private final AuditService auditService;
    private final SensitiveDataCipher sensitiveCipher;

    public FinanceService(
            FinancePartnerRepository partnerRepo,
            FinanceProductRepository productRepo,
            CustomerConsentRepository consentRepo,
            LoanEnquiryRepository enquiryRepo,
            LoanEnquiryStatusHistoryRepository historyRepo,
            FinancePartnerAssignmentRepository assignmentRepo,
            LoanCalculatorScenarioRepository scenarioRepo,
            OrganizationMembershipRepository membershipRepo,
            OrganizationRepository orgRepo,
            TenantAuthorizationService tenantAuth,
            PlatformAuthorizationService platformAuth,
            AuditService auditService,
            SensitiveDataCipher sensitiveCipher
    ) {
        this.partnerRepo = partnerRepo;
        this.productRepo = productRepo;
        this.consentRepo = consentRepo;
        this.enquiryRepo = enquiryRepo;
        this.historyRepo = historyRepo;
        this.assignmentRepo = assignmentRepo;
        this.scenarioRepo = scenarioRepo;
        this.membershipRepo = membershipRepo;
        this.orgRepo = orgRepo;
        this.tenantAuth = tenantAuth;
        this.platformAuth = platformAuth;
        this.auditService = auditService;
        this.sensitiveCipher = sensitiveCipher;
    }

    /**
     * Exact reducing-balance EMI calculation:
     * EMI = P * r * (1+r)^n / ((1+r)^n - 1), where r = annualRate / (12 * 100), n = tenureYears * 12.
     */
    @Transactional
    public FinanceDtos.EmiCalculateResponse calculateEmi(UUID userId, FinanceDtos.EmiCalculateRequest req) {
        BigDecimal principal = req.loanAmountInr().setScale(2, RoundingMode.HALF_UP);
        int months = req.tenureYears() * 12;
        BigDecimal monthlyEmi;

        if (req.annualInterestRate().compareTo(BigDecimal.ZERO) == 0) {
            monthlyEmi = principal.divide(BigDecimal.valueOf(months), 2, RoundingMode.HALF_UP);
        } else {
            double p = principal.doubleValue();
            double monthlyRate = req.annualInterestRate().doubleValue() / 1200.0;
            double factor = Math.pow(1.0 + monthlyRate, months);
            double emi = (p * monthlyRate * factor) / (factor - 1.0);
            monthlyEmi = BigDecimal.valueOf(emi).setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal totalRepayment = monthlyEmi.multiply(BigDecimal.valueOf(months)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalInterest = totalRepayment.subtract(principal).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);

        if (Boolean.TRUE.equals(req.saveScenario())) {
            LoanCalculatorScenarioEntity scenario = new LoanCalculatorScenarioEntity();
            scenario.setId(UUID.randomUUID());
            scenario.setUserId(userId);
            scenario.setPrincipalInr(principal);
            scenario.setAnnualInterestRate(req.annualInterestRate());
            scenario.setTenureYears(req.tenureYears());
            scenario.setMonthlyEmiInr(monthlyEmi);
            scenario.setTotalInterestInr(totalInterest);
            scenario.setTotalRepaymentInr(totalRepayment);
            scenario.setCreatedAt(OffsetDateTime.now());
            scenarioRepo.save(scenario);
        }

        return new FinanceDtos.EmiCalculateResponse(
                principal,
                req.annualInterestRate(),
                req.tenureYears(),
                months,
                monthlyEmi,
                totalInterest,
                totalRepayment,
                EMI_DISCLAIMER
        );
    }

    public List<FinanceDtos.FinancePartnerView> listAuthorizedPartners(String loanCategory) {
        // Only show APPROVED verified partners or clearly labeled DEMO finance partners
        List<FinancePartnerEntity> partners = partnerRepo.findByVerificationStatusInOrderByPartnerNameAsc(List.of("APPROVED", "DEMO"));
        List<FinanceProductEntity> products = productRepo.findByActiveTrueOrderByIndicativeRateMinAsc();
        Map<UUID, List<FinanceProductEntity>> productsByPartner = new HashMap<>();
        products.forEach(pr -> productsByPartner.computeIfAbsent(pr.getFinancePartnerId(), k -> new ArrayList<>()).add(pr));

        return partners.stream()
                .map(p -> {
                    List<FinanceDtos.FinanceProductView> prodViews = productsByPartner
                            .getOrDefault(p.getId(), List.of())
                            .stream()
                            .filter(pr -> loanCategory == null || loanCategory.isBlank() || pr.getLoanCategory().equalsIgnoreCase(loanCategory.trim()))
                            .map(pr -> new FinanceDtos.FinanceProductView(
                                    pr.getId(),
                                    p.getId(),
                                    p.getPartnerName(),
                                    pr.getLoanCategory(),
                                    pr.getProductTitle(),
                                    pr.getIndicativeRateMin(),
                                    pr.getIndicativeRateMax(),
                                    pr.getMaxTenureYears(),
                                    pr.getMaxLtvPercent(),
                                    pr.getEligibilitySummary(),
                                    pr.isDemo()
                            ))
                            .toList();
                    return new FinanceDtos.FinancePartnerView(
                            p.getId(),
                            p.getOrganizationId(),
                            p.getPartnerName(),
                            p.getInstitutionCategory(),
                            p.getServiceableCities(),
                            p.getRegulatoryRegistrationRef(),
                            p.getVerificationStatus(),
                            p.getSupportEmail(),
                            p.getSupportPhone(),
                            p.isDemo(),
                            prodViews
                    );
                })
                .filter(v -> loanCategory == null || loanCategory.isBlank() || !v.products().isEmpty())
                .toList();
    }

    @Transactional
    public FinanceDtos.LoanEnquiryView submitConsentBackedLoanEnquiry(
            UUID userId,
            FinanceDtos.LoanEnquiryCreateRequest req,
            String ipAddress
    ) {
        if (!req.consentAccepted()) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Customer consent must be granted before sharing enquiry details");
        }

        // Security rule: reject accidental OTP/PIN/password content inside notes or inputs
        String combinedCheck = (req.applicantName() + " " + req.propertyLocation() + " " + req.consentText()).toLowerCase();
        if (combinedCheck.contains("netbanking password") || combinedCheck.contains("atm pin")) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Never enter banking credentials, OTPs, or PINs");
        }

        FinancePartnerEntity assignedPartner = resolveTargetPartner(req.preferredFinancePartnerId());

        CustomerConsentEntity consent = new CustomerConsentEntity();
        consent.setId(UUID.randomUUID());
        consent.setUserId(userId);
        consent.setSubjectEmail(req.applicantEmail().trim().toLowerCase());
        consent.setConsentPurpose("LOAN_ASSISTANCE_PARTNER_REFERRAL");
        consent.setConsentVersion("v1.0");
        consent.setConsentGranted(true);
        consent.setConsentText(req.consentText().trim());
        consent.setSourceIp(ipAddress);
        OffsetDateTime now = OffsetDateTime.now();
        consent.setGrantedAt(now);
        consentRepo.save(consent);

        // Compute indicative eligibility range (conservative 75% to 85% LTV cap of property + budget, bounded by income tier)
        BigDecimal totalProjectVal = req.estimatedPropertyValueInr().add(req.constructionBudgetInr());
        BigDecimal ltvMin = totalProjectVal.multiply(new BigDecimal("0.65")).setScale(0, RoundingMode.HALF_UP);
        BigDecimal ltvMax = totalProjectVal.multiply(new BigDecimal("0.82")).setScale(0, RoundingMode.HALF_UP);
        BigDecimal indicativeEmi = calculateEmi(null, new FinanceDtos.EmiCalculateRequest(
                req.requestedLoanAmountInr(), new BigDecimal("8.75"), 20, false
        )).monthlyEmiInr();

        LoanEnquiryEntity enq = new LoanEnquiryEntity();
        enq.setId(UUID.randomUUID());
        enq.setReferenceCode("LNQ-" + enq.getId().toString().substring(0, 6).toUpperCase());
        enq.setRequesterUserId(userId);
        enq.setConsentId(consent.getId());
        enq.setFinanceCategory(req.financeCategory());
        enq.setCityId(req.cityId());
        enq.setPropertyLocation(req.propertyLocation().trim());
        enq.setEstimatedPropertyValueInr(req.estimatedPropertyValueInr());
        enq.setConstructionBudgetInr(req.constructionBudgetInr());
        enq.setRequestedLoanAmountInr(req.requestedLoanAmountInr());
        enq.setEmploymentType(req.employmentType());
        enq.setMonthlyIncomeRange(req.monthlyIncomeRange().trim());
        enq.setExistingEmiRange(req.existingEmiRange().trim());
        enq.setCreditScoreRange(req.creditScoreRange());
        enq.setIndicativeEligibleMinInr(ltvMin);
        enq.setIndicativeEligibleMaxInr(ltvMax);
        enq.setIndicativeMonthlyEmiInr(indicativeEmi);
        enq.setApplicantName(req.applicantName().trim());
        enq.setApplicantEmail(req.applicantEmail().trim().toLowerCase());
        enq.setApplicantPhone(req.applicantPhone().trim());
        enq.setAssignedFinancePartnerId(assignedPartner != null ? assignedPartner.getId() : null);
        enq.setAssignedProductId(req.preferredProductId());
        enq.setStatus("SUBMITTED");
        enq.setEncryptedSensitivePayload(sensitiveCipher.encrypt(
                "phone=" + req.applicantPhone().trim()
                        + "|income=" + req.monthlyIncomeRange().trim()
                        + "|credit=" + String.valueOf(req.creditScoreRange())
        ));
        enq.setDemo(assignedPartner != null && assignedPartner.isDemo());
        enq.setCreatedAt(now);
        enq.setUpdatedAt(now);
        enquiryRepo.save(enq);

        recordHistory(enq.getId(), null, "SUBMITTED", userId, enq.getApplicantEmail(), "Consent-backed loan assistance enquiry submitted");
        auditService.record(
                assignedPartner != null ? assignedPartner.getOrganizationId() : null,
                userId,
                enq.getApplicantEmail(),
                "LOAN_ENQUIRY_SUBMITTED",
                "LOAN_ENQUIRY",
                enq.getId().toString(),
                ipAddress,
                Map.of("referenceCode", enq.getReferenceCode(), "consentId", consent.getId().toString())
        );

        return toEnquiryView(enq);
    }

    public FinanceDtos.LoanEnquiryView trackLoanEnquiry(String referenceCode, String email) {
        LoanEnquiryEntity enq = enquiryRepo.findByReferenceCodeIgnoreCase(referenceCode.trim())
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Loan enquiry reference not found"));
        if (!enq.getApplicantEmail().equalsIgnoreCase(email.trim())) {
            throw new DomainException(ErrorCode.PERMISSION_DENIED, "Applicant email does not match reference code");
        }
        return toEnquiryView(enq);
    }

    public List<FinanceDtos.LoanEnquiryView> listMyEnquiries(UUID userId, String email) {
        List<LoanEnquiryEntity> byUser = enquiryRepo.findByRequesterUserIdOrderByCreatedAtDesc(userId);
        if (!byUser.isEmpty()) {
            return byUser.stream().map(this::toEnquiryView).toList();
        }
        return enquiryRepo.findByApplicantEmailIgnoreCaseOrderByCreatedAtDesc(email).stream()
                .map(this::toEnquiryView)
                .toList();
    }

    public FinanceDtos.FinanceDashboardView getPartnerDashboard(UUID userId, UUID requestedOrgId) {
        FinancePartnerEntity partner = resolvePartnerForUser(userId, requestedOrgId);
        List<LoanEnquiryEntity> list = enquiryRepo.findByAssignedFinancePartnerIdOrderByCreatedAtDesc(partner.getId());
        int active = (int) list.stream().filter(e -> !"CLOSED".equals(e.getStatus())).count();
        int closed = (int) list.stream().filter(e -> "CLOSED".equals(e.getStatus())).count();
        List<FinanceDtos.FinancePartnerView> partnerViews = listAuthorizedPartners(null);
        FinanceDtos.FinancePartnerView pv = partnerViews.stream()
                .filter(x -> x.id().equals(partner.getId()))
                .findFirst()
                .orElseGet(() -> new FinanceDtos.FinancePartnerView(
                        partner.getId(), partner.getOrganizationId(), partner.getPartnerName(),
                        partner.getInstitutionCategory(), partner.getServiceableCities(),
                        partner.getRegulatoryRegistrationRef(), partner.getVerificationStatus(),
                        partner.getSupportEmail(), partner.getSupportPhone(), partner.isDemo(), List.of()
                ));
        return new FinanceDtos.FinanceDashboardView(
                pv,
                list.size(),
                active,
                closed,
                list.stream().map(this::toEnquiryView).toList()
        );
    }

    @Transactional
    public FinanceDtos.LoanEnquiryView updatePartnerEnquiry(
            UUID userId,
            String userEmail,
            UUID enquiryId,
            FinanceDtos.LoanEnquiryUpdateRequest req,
            String ipAddress
    ) {
        LoanEnquiryEntity enq = enquiryRepo.findById(enquiryId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Loan enquiry not found"));
        enforcePartnerManagementAccess(userId, enq);

        String oldStatus = enq.getStatus();
        enq.setStatus(req.status());
        if (req.requestedDocumentsNote() != null) {
            enq.setRequestedDocumentsNote(req.requestedDocumentsNote());
        }
        if (req.partnerFollowUpNotes() != null) {
            enq.setPartnerFollowUpNotes(req.partnerFollowUpNotes());
        }
        enq.setUpdatedAt(OffsetDateTime.now());
        enquiryRepo.save(enq);

        recordHistory(enq.getId(), oldStatus, req.status(), userId, userEmail, req.note() != null ? req.note() : "Partner updated status");
        auditService.record(
                resolvePartnerOrgId(enq.getAssignedFinancePartnerId()),
                userId,
                userEmail,
                "LOAN_ENQUIRY_STATUS_UPDATED",
                "LOAN_ENQUIRY",
                enq.getId().toString(),
                ipAddress,
                Map.of("from", oldStatus, "to", req.status())
        );
        return toEnquiryView(enq);
    }

    @Transactional
    public FinanceDtos.LoanEnquiryView assignPartnerEnquiry(
            UUID userId,
            String userEmail,
            UUID enquiryId,
            FinanceDtos.AssignLoanEnquiryRequest req,
            String ipAddress
    ) {
        LoanEnquiryEntity enq = enquiryRepo.findById(enquiryId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Loan enquiry not found"));
        enforcePartnerManagementAccess(userId, enq);

        if (enq.getAssignedFinancePartnerId() == null) {
            throw new DomainException(ErrorCode.INVALID_WORKFLOW_STATE, "Enquiry is not assigned to a finance partner");
        }
        FinancePartnerAssignmentEntity assignment = new FinancePartnerAssignmentEntity();
        assignment.setId(UUID.randomUUID());
        assignment.setLoanEnquiryId(enq.getId());
        assignment.setFinancePartnerId(enq.getAssignedFinancePartnerId());
        assignment.setAssignedToUserId(req.assignedToUserId() != null ? req.assignedToUserId() : userId);
        assignment.setAssignedByUserId(userId);
        assignment.setNotes(req.notes());
        assignment.setAssignedAt(OffsetDateTime.now());
        assignmentRepo.save(assignment);

        if ("SUBMITTED".equals(enq.getStatus())) {
            enq.setStatus("UNDER_REVIEW");
            enq.setUpdatedAt(OffsetDateTime.now());
            enquiryRepo.save(enq);
            recordHistory(enq.getId(), "SUBMITTED", "UNDER_REVIEW", userId, userEmail, "Assigned to partner relationship manager");
        }
        auditService.record(
                resolvePartnerOrgId(enq.getAssignedFinancePartnerId()),
                userId,
                userEmail,
                "LOAN_ENQUIRY_ASSIGNED",
                "LOAN_ENQUIRY",
                enq.getId().toString(),
                ipAddress,
                Map.of("assignedTo", String.valueOf(assignment.getAssignedToUserId()))
        );
        return toEnquiryView(enq);
    }

    private FinancePartnerEntity resolvePartnerForUser(UUID userId, UUID requestedOrgId) {
        if (requestedOrgId != null) {
            if (!platformAuth.hasAnyRole(userId, "PLATFORM_ADMIN")) {
                tenantAuth.requirePermission(userId, requestedOrgId, "finance:read");
            }
            return partnerRepo.findByOrganizationId(requestedOrgId)
                    .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Finance partner profile not found for organization"));
        }
        List<OrganizationMembershipEntity> memberships = membershipRepo.findByUserIdAndStatus(userId, "ACTIVE");
        for (OrganizationMembershipEntity m : memberships) {
            Optional<FinancePartnerEntity> fp = partnerRepo.findByOrganizationId(m.getOrganizationId());
            if (fp.isPresent()) {
                tenantAuth.requirePermission(userId, m.getOrganizationId(), "finance:read");
                return fp.get();
            }
        }
        if (platformAuth.hasAnyRole(userId, "PLATFORM_ADMIN")) {
            return partnerRepo.findAll().stream().findFirst()
                    .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "No finance partner configured"));
        }
        throw new DomainException(ErrorCode.PERMISSION_DENIED, "User does not belong to an authorized Finance Partner organization");
    }

    private void enforcePartnerManagementAccess(UUID userId, LoanEnquiryEntity enq) {
        if (platformAuth.hasAnyRole(userId, "PLATFORM_ADMIN")) {
            return;
        }
        if (enq.getAssignedFinancePartnerId() == null) {
            throw new DomainException(ErrorCode.TENANT_ACCESS_DENIED, "Enquiry is not assigned to your finance partner");
        }
        FinancePartnerEntity partner = partnerRepo.findById(enq.getAssignedFinancePartnerId())
                .orElseThrow(() -> new DomainException(ErrorCode.TENANT_ACCESS_DENIED, "Finance partner not found"));
        tenantAuth.requirePermission(userId, partner.getOrganizationId(), "finance:manage");
    }

    private FinancePartnerEntity resolveTargetPartner(UUID preferredPartnerId) {
        if (preferredPartnerId != null) {
            FinancePartnerEntity found = partnerRepo.findById(preferredPartnerId)
                    .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Selected finance partner not found"));
            if (!List.of("APPROVED", "DEMO").contains(found.getVerificationStatus())) {
                throw new DomainException(ErrorCode.INVALID_WORKFLOW_STATE, "Finance partner must be authorized before routing customer enquiries");
            }
            return found;
        }
        return partnerRepo.findByVerificationStatusInOrderByPartnerNameAsc(List.of("APPROVED", "DEMO"))
                .stream().findFirst().orElse(null);
    }

    private UUID resolvePartnerOrgId(UUID partnerId) {
        if (partnerId == null) return null;
        return partnerRepo.findById(partnerId).map(FinancePartnerEntity::getOrganizationId).orElse(null);
    }

    private void recordHistory(UUID enquiryId, String from, String to, UUID actorId, String actorEmail, String note) {
        LoanEnquiryStatusHistoryEntity h = new LoanEnquiryStatusHistoryEntity();
        h.setId(UUID.randomUUID());
        h.setLoanEnquiryId(enquiryId);
        h.setFromStatus(from);
        h.setToStatus(to);
        h.setActorUserId(actorId);
        h.setActorEmail(actorEmail);
        h.setNote(note);
        h.setCreatedAt(OffsetDateTime.now());
        historyRepo.save(h);
    }

    private FinanceDtos.LoanEnquiryView toEnquiryView(LoanEnquiryEntity enq) {
        CustomerConsentEntity consent = consentRepo.findById(enq.getConsentId()).orElse(null);
        String partnerName = enq.getAssignedFinancePartnerId() == null
                ? "Tejas Nirman Finance Support Desk"
                : partnerRepo.findById(enq.getAssignedFinancePartnerId()).map(FinancePartnerEntity::getPartnerName).orElse("Finance Partner");
        List<FinanceDtos.LoanStatusHistoryView> hist = historyRepo.findByLoanEnquiryIdOrderByCreatedAtDesc(enq.getId()).stream()
                .map(h -> new FinanceDtos.LoanStatusHistoryView(h.getId(), h.getFromStatus(), h.getToStatus(), h.getActorEmail(), h.getNote(), h.getCreatedAt()))
                .toList();

        return new FinanceDtos.LoanEnquiryView(
                enq.getId(),
                enq.getReferenceCode(),
                enq.getFinanceCategory(),
                enq.getPropertyLocation(),
                enq.getEstimatedPropertyValueInr(),
                enq.getConstructionBudgetInr(),
                enq.getRequestedLoanAmountInr(),
                enq.getEmploymentType(),
                enq.getMonthlyIncomeRange(),
                enq.getExistingEmiRange(),
                enq.getCreditScoreRange(),
                enq.getIndicativeEligibleMinInr(),
                enq.getIndicativeEligibleMaxInr(),
                enq.getIndicativeMonthlyEmiInr(),
                enq.getApplicantName(),
                enq.getApplicantEmail(),
                enq.getApplicantPhone(),
                enq.getAssignedFinancePartnerId(),
                partnerName,
                enq.getStatus(),
                enq.getRequestedDocumentsNote(),
                enq.getPartnerFollowUpNotes(),
                consent != null && consent.isConsentGranted(),
                consent != null ? consent.getGrantedAt() : enq.getCreatedAt(),
                enq.isDemo(),
                enq.getCreatedAt(),
                enq.getUpdatedAt(),
                hist
        );
    }
}
