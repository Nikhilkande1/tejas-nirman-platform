package com.tejasnirman.marketplace;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "business_profiles")
public class BusinessProfileEntity {
    @Id
    private UUID id;
    @Column(name = "organization_id")
    private UUID organizationId;
    @Column(name = "owner_user_id")
    private UUID ownerUserId;
    @Column(name = "business_name", nullable = false, length = 180)
    private String businessName;
    @Column(nullable = false, unique = true, length = 160)
    private String slug;
    @Column(name = "business_category", nullable = false, length = 48)
    private String businessCategory;
    @Column(name = "registration_number", length = 80)
    private String registrationNumber;
    @Column(name = "city_id", nullable = false)
    private UUID cityId;
    @Column(name = "service_areas_text", nullable = false, length = 400)
    private String serviceAreasText;
    @Column(name = "address_line1", nullable = false, length = 240)
    private String addressLine1;
    @Column(nullable = false, length = 12)
    private String pincode;
    @Column(name = "contact_name", nullable = false, length = 160)
    private String contactName;
    @Column(name = "contact_email", nullable = false, length = 180)
    private String contactEmail;
    @Column(name = "contact_phone", nullable = false, length = 30)
    private String contactPhone;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String specialties;
    @Column(name = "portfolio_summary", columnDefinition = "TEXT")
    private String portfolioSummary;
    @Column(name = "image_url", nullable = false, length = 500)
    private String imageUrl;
    @Column(name = "verification_status", nullable = false, length = 32)
    private String verificationStatus;
    @Column(name = "reviewer_notes", columnDefinition = "TEXT")
    private String reviewerNotes;
    @Column(name = "reviewed_by")
    private UUID reviewedBy;
    @Column(name = "reviewed_at")
    private OffsetDateTime reviewedAt;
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
    public UUID getOwnerUserId() { return ownerUserId; }
    public void setOwnerUserId(UUID ownerUserId) { this.ownerUserId = ownerUserId; }
    public String getBusinessName() { return businessName; }
    public void setBusinessName(String businessName) { this.businessName = businessName; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getBusinessCategory() { return businessCategory; }
    public void setBusinessCategory(String businessCategory) { this.businessCategory = businessCategory; }
    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
    public UUID getCityId() { return cityId; }
    public void setCityId(UUID cityId) { this.cityId = cityId; }
    public String getServiceAreasText() { return serviceAreasText; }
    public void setServiceAreasText(String serviceAreasText) { this.serviceAreasText = serviceAreasText; }
    public String getAddressLine1() { return addressLine1; }
    public void setAddressLine1(String addressLine1) { this.addressLine1 = addressLine1; }
    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }
    public String getContactName() { return contactName; }
    public void setContactName(String contactName) { this.contactName = contactName; }
    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }
    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }
    public String getSpecialties() { return specialties; }
    public void setSpecialties(String specialties) { this.specialties = specialties; }
    public String getPortfolioSummary() { return portfolioSummary; }
    public void setPortfolioSummary(String portfolioSummary) { this.portfolioSummary = portfolioSummary; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(String verificationStatus) { this.verificationStatus = verificationStatus; }
    public String getReviewerNotes() { return reviewerNotes; }
    public void setReviewerNotes(String reviewerNotes) { this.reviewerNotes = reviewerNotes; }
    public UUID getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(UUID reviewedBy) { this.reviewedBy = reviewedBy; }
    public OffsetDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(OffsetDateTime reviewedAt) { this.reviewedAt = reviewedAt; }
    public boolean isDemo() { return demo; }
    public void setDemo(boolean demo) { this.demo = demo; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
