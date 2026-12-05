package com.tejasnirman.finance;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class FinanceDtos {
    private FinanceDtos() {}

    public record EmiCalculateRequest(
            @NotNull @DecimalMin("50000") @DecimalMax("500000000") BigDecimal loanAmountInr,
            @NotNull @DecimalMin("0.00") @DecimalMax("36.00") BigDecimal annualInterestRate,
            @Min(1) @Max(40) int tenureYears,
            Boolean saveScenario
    ) {}

    public record EmiCalculateResponse(
            BigDecimal loanAmountInr,
            BigDecimal annualInterestRate,
            int tenureYears,
            int tenureMonths,
            BigDecimal monthlyEmiInr,
            BigDecimal totalInterestInr,
            BigDecimal totalRepaymentInr,
            String disclaimer
    ) {}

    public record FinanceProductView(
            UUID id,
            UUID financePartnerId,
            String partnerName,
            String loanCategory,
            String productTitle,
            BigDecimal indicativeRateMin,
            BigDecimal indicativeRateMax,
            int maxTenureYears,
            int maxLtvPercent,
            String eligibilitySummary,
            boolean demo
    ) {}

    public record FinancePartnerView(
            UUID id,
            UUID organizationId,
            String partnerName,
            String institutionCategory,
            String serviceableCities,
            String regulatoryRegistrationRef,
            String verificationStatus,
            String supportEmail,
            String supportPhone,
            boolean demo,
            List<FinanceProductView> products
    ) {}

    public record LoanEnquiryCreateRequest(
            @NotBlank @Pattern(regexp = "^(HOME_PURCHASE|HOME_CONSTRUCTION|PLOT_PURCHASE|PLOT_PLUS_CONSTRUCTION|HOME_RENOVATION|HOME_EXTENSION|HOME_IMPROVEMENT|BALANCE_TRANSFER|LOAN_TOP_UP)$")
            String financeCategory,
            UUID cityId,
            @NotBlank @Size(min = 2, max = 220) String propertyLocation,
            @NotNull @DecimalMin("100000") @DecimalMax("1000000000") BigDecimal estimatedPropertyValueInr,
            @NotNull @DecimalMin("0") @DecimalMax("500000000") BigDecimal constructionBudgetInr,
            @NotNull @DecimalMin("100000") @DecimalMax("500000000") BigDecimal requestedLoanAmountInr,
            @NotBlank @Pattern(regexp = "^(SALARIED|SELF_EMPLOYED_PROFESSIONAL|BUSINESS_OWNER|NRI)$")
            String employmentType,
            @NotBlank @Size(min = 2, max = 64) String monthlyIncomeRange,
            @NotBlank @Size(min = 1, max = 64) String existingEmiRange,
            @Size(max = 64) String creditScoreRange,
            @NotBlank @Size(min = 2, max = 160) String applicantName,
            @NotBlank @Email @Size(max = 180) String applicantEmail,
            @NotBlank @Pattern(regexp = "^[0-9+\\-\\s]{8,20}$") String applicantPhone,
            UUID preferredFinancePartnerId,
            UUID preferredProductId,
            @AssertTrue(message = "Explicit customer consent is required before sharing finance enquiry details")
            boolean consentAccepted,
            @NotBlank @Size(min = 15, max = 1000) String consentText
    ) {}

    public record LoanStatusHistoryView(
            UUID id,
            String fromStatus,
            String toStatus,
            String actorEmail,
            String note,
            OffsetDateTime createdAt
    ) {}

    public record LoanEnquiryView(
            UUID id,
            String referenceCode,
            String financeCategory,
            String propertyLocation,
            BigDecimal estimatedPropertyValueInr,
            BigDecimal constructionBudgetInr,
            BigDecimal requestedLoanAmountInr,
            String employmentType,
            String monthlyIncomeRange,
            String existingEmiRange,
            String creditScoreRange,
            BigDecimal indicativeEligibleMinInr,
            BigDecimal indicativeEligibleMaxInr,
            BigDecimal indicativeMonthlyEmiInr,
            String applicantName,
            String applicantEmail,
            String applicantPhone,
            UUID assignedFinancePartnerId,
            String assignedPartnerName,
            String status,
            String requestedDocumentsNote,
            String partnerFollowUpNotes,
            boolean consentGranted,
            OffsetDateTime consentGrantedAt,
            boolean demo,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt,
            List<LoanStatusHistoryView> history
    ) {}

    public record LoanEnquiryUpdateRequest(
            @NotBlank @Pattern(regexp = "^(SUBMITTED|UNDER_REVIEW|DOCUMENTS_REQUESTED|REFERRED_TO_PARTNER|PARTNER_CONTACTED|APPLICATION_IN_PROGRESS|CLOSED)$")
            String status,
            @Size(max = 1500) String requestedDocumentsNote,
            @Size(max = 1500) String partnerFollowUpNotes,
            @Size(max = 500) String note
    ) {}

    public record AssignLoanEnquiryRequest(
            UUID assignedToUserId,
            @Size(max = 500) String notes
    ) {}

    public record FinanceDashboardView(
            FinancePartnerView partner,
            int totalEnquiries,
            int activeEnquiries,
            int closedEnquiries,
            List<LoanEnquiryView> enquiries
    ) {}
}
