package com.tejasnirman.finance;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "loan_enquiries")
public class LoanEnquiryEntity {
    @Id
    private UUID id;
    @Column(name = "reference_code", nullable = false, unique = true, length = 32)
    private String referenceCode;
    @Column(name = "requester_user_id")
    private UUID requesterUserId;
    @Column(name = "consent_id", nullable = false)
    private UUID consentId;
    @Column(name = "finance_category", nullable = false, length = 48)
    private String financeCategory;
    @Column(name = "city_id")
    private UUID cityId;
    @Column(name = "property_location", nullable = false, length = 220)
    private String propertyLocation;
    @Column(name = "estimated_property_value_inr", nullable = false, precision = 16, scale = 2)
    private BigDecimal estimatedPropertyValueInr;
    @Column(name = "construction_budget_inr", nullable = false, precision = 16, scale = 2)
    private BigDecimal constructionBudgetInr;
    @Column(name = "requested_loan_amount_inr", nullable = false, precision = 16, scale = 2)
    private BigDecimal requestedLoanAmountInr;
    @Column(name = "employment_type", nullable = false, length = 48)
    private String employmentType;
    @Column(name = "monthly_income_range", nullable = false, length = 64)
    private String monthlyIncomeRange;
    @Column(name = "existing_emi_range", nullable = false, length = 64)
    private String existingEmiRange;
    @Column(name = "credit_score_range", length = 64)
    private String creditScoreRange;
    @Column(name = "indicative_eligible_min_inr", nullable = false, precision = 16, scale = 2)
    private BigDecimal indicativeEligibleMinInr;
    @Column(name = "indicative_eligible_max_inr", nullable = false, precision = 16, scale = 2)
    private BigDecimal indicativeEligibleMaxInr;
    @Column(name = "indicative_monthly_emi_inr", nullable = false, precision = 14, scale = 2)
    private BigDecimal indicativeMonthlyEmiInr;
    @Column(name = "applicant_name", nullable = false, length = 160)
    private String applicantName;
    @Column(name = "applicant_email", nullable = false, length = 180)
    private String applicantEmail;
    @Column(name = "applicant_phone", nullable = false, length = 30)
    private String applicantPhone;
    @Column(name = "assigned_finance_partner_id")
    private UUID assignedFinancePartnerId;
    @Column(name = "assigned_product_id")
    private UUID assignedProductId;
    @Column(nullable = false, length = 32)
    private String status;
    @Column(name = "requested_documents_note", columnDefinition = "TEXT")
    private String requestedDocumentsNote;
    @Column(name = "partner_follow_up_notes", columnDefinition = "TEXT")
    private String partnerFollowUpNotes;
    @Column(name = "encrypted_sensitive_payload", columnDefinition = "TEXT")
    private String encryptedSensitivePayload;
    @Column(name = "is_demo", nullable = false)
    private boolean demo;
    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getReferenceCode() { return referenceCode; }
    public void setReferenceCode(String referenceCode) { this.referenceCode = referenceCode; }
    public UUID getRequesterUserId() { return requesterUserId; }
    public void setRequesterUserId(UUID requesterUserId) { this.requesterUserId = requesterUserId; }
    public UUID getConsentId() { return consentId; }
    public void setConsentId(UUID consentId) { this.consentId = consentId; }
    public String getFinanceCategory() { return financeCategory; }
    public void setFinanceCategory(String financeCategory) { this.financeCategory = financeCategory; }
    public UUID getCityId() { return cityId; }
    public void setCityId(UUID cityId) { this.cityId = cityId; }
    public String getPropertyLocation() { return propertyLocation; }
    public void setPropertyLocation(String propertyLocation) { this.propertyLocation = propertyLocation; }
    public BigDecimal getEstimatedPropertyValueInr() { return estimatedPropertyValueInr; }
    public void setEstimatedPropertyValueInr(BigDecimal estimatedPropertyValueInr) { this.estimatedPropertyValueInr = estimatedPropertyValueInr; }
    public BigDecimal getConstructionBudgetInr() { return constructionBudgetInr; }
    public void setConstructionBudgetInr(BigDecimal constructionBudgetInr) { this.constructionBudgetInr = constructionBudgetInr; }
    public BigDecimal getRequestedLoanAmountInr() { return requestedLoanAmountInr; }
    public void setRequestedLoanAmountInr(BigDecimal requestedLoanAmountInr) { this.requestedLoanAmountInr = requestedLoanAmountInr; }
    public String getEmploymentType() { return employmentType; }
    public void setEmploymentType(String employmentType) { this.employmentType = employmentType; }
    public String getMonthlyIncomeRange() { return monthlyIncomeRange; }
    public void setMonthlyIncomeRange(String monthlyIncomeRange) { this.monthlyIncomeRange = monthlyIncomeRange; }
    public String getExistingEmiRange() { return existingEmiRange; }
    public void setExistingEmiRange(String existingEmiRange) { this.existingEmiRange = existingEmiRange; }
    public String getCreditScoreRange() { return creditScoreRange; }
    public void setCreditScoreRange(String creditScoreRange) { this.creditScoreRange = creditScoreRange; }
    public BigDecimal getIndicativeEligibleMinInr() { return indicativeEligibleMinInr; }
    public void setIndicativeEligibleMinInr(BigDecimal indicativeEligibleMinInr) { this.indicativeEligibleMinInr = indicativeEligibleMinInr; }
    public BigDecimal getIndicativeEligibleMaxInr() { return indicativeEligibleMaxInr; }
    public void setIndicativeEligibleMaxInr(BigDecimal indicativeEligibleMaxInr) { this.indicativeEligibleMaxInr = indicativeEligibleMaxInr; }
    public BigDecimal getIndicativeMonthlyEmiInr() { return indicativeMonthlyEmiInr; }
    public void setIndicativeMonthlyEmiInr(BigDecimal indicativeMonthlyEmiInr) { this.indicativeMonthlyEmiInr = indicativeMonthlyEmiInr; }
    public String getApplicantName() { return applicantName; }
    public void setApplicantName(String applicantName) { this.applicantName = applicantName; }
    public String getApplicantEmail() { return applicantEmail; }
    public void setApplicantEmail(String applicantEmail) { this.applicantEmail = applicantEmail; }
    public String getApplicantPhone() { return applicantPhone; }
    public void setApplicantPhone(String applicantPhone) { this.applicantPhone = applicantPhone; }
    public UUID getAssignedFinancePartnerId() { return assignedFinancePartnerId; }
    public void setAssignedFinancePartnerId(UUID assignedFinancePartnerId) { this.assignedFinancePartnerId = assignedFinancePartnerId; }
    public UUID getAssignedProductId() { return assignedProductId; }
    public void setAssignedProductId(UUID assignedProductId) { this.assignedProductId = assignedProductId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRequestedDocumentsNote() { return requestedDocumentsNote; }
    public void setRequestedDocumentsNote(String requestedDocumentsNote) { this.requestedDocumentsNote = requestedDocumentsNote; }
    public String getPartnerFollowUpNotes() { return partnerFollowUpNotes; }
    public void setPartnerFollowUpNotes(String partnerFollowUpNotes) { this.partnerFollowUpNotes = partnerFollowUpNotes; }
    public String getEncryptedSensitivePayload() { return encryptedSensitivePayload; }
    public void setEncryptedSensitivePayload(String encryptedSensitivePayload) { this.encryptedSensitivePayload = encryptedSensitivePayload; }
    public boolean isDemo() { return demo; }
    public void setDemo(boolean demo) { this.demo = demo; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
