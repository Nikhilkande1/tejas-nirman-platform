package com.tejasnirman.finance;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "finance_partners")
public class FinancePartnerEntity {
    @Id
    private UUID id;
    @Column(name = "organization_id", nullable = false, unique = true)
    private UUID organizationId;
    @Column(name = "business_profile_id")
    private UUID businessProfileId;
    @Column(name = "partner_name", nullable = false, length = 180)
    private String partnerName;
    @Column(name = "institution_category", nullable = false, length = 64)
    private String institutionCategory;
    @Column(name = "serviceable_cities", nullable = false, columnDefinition = "TEXT")
    private String serviceableCities;
    @Column(name = "regulatory_registration_ref", length = 120)
    private String regulatoryRegistrationRef;
    @Column(name = "verification_status", nullable = false, length = 32)
    private String verificationStatus;
    @Column(name = "support_email", nullable = false, length = 180)
    private String supportEmail;
    @Column(name = "support_phone", nullable = false, length = 30)
    private String supportPhone;
    @Column(name = "is_demo", nullable = false)
    private boolean demo;
    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getOrganizationId() { return organizationId; }
    public void setOrganizationId(UUID organizationId) { this.organizationId = organizationId; }
    public UUID getBusinessProfileId() { return businessProfileId; }
    public void setBusinessProfileId(UUID businessProfileId) { this.businessProfileId = businessProfileId; }
    public String getPartnerName() { return partnerName; }
    public void setPartnerName(String partnerName) { this.partnerName = partnerName; }
    public String getInstitutionCategory() { return institutionCategory; }
    public void setInstitutionCategory(String institutionCategory) { this.institutionCategory = institutionCategory; }
    public String getServiceableCities() { return serviceableCities; }
    public void setServiceableCities(String serviceableCities) { this.serviceableCities = serviceableCities; }
    public String getRegulatoryRegistrationRef() { return regulatoryRegistrationRef; }
    public void setRegulatoryRegistrationRef(String regulatoryRegistrationRef) { this.regulatoryRegistrationRef = regulatoryRegistrationRef; }
    public String getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(String verificationStatus) { this.verificationStatus = verificationStatus; }
    public String getSupportEmail() { return supportEmail; }
    public void setSupportEmail(String supportEmail) { this.supportEmail = supportEmail; }
    public String getSupportPhone() { return supportPhone; }
    public void setSupportPhone(String supportPhone) { this.supportPhone = supportPhone; }
    public boolean isDemo() { return demo; }
    public void setDemo(boolean demo) { this.demo = demo; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
