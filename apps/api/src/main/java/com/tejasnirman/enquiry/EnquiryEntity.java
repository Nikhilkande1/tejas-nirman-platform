package com.tejasnirman.enquiry;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "customer_enquiries")
public class EnquiryEntity {
    @Id
    private UUID id;

    @Column(name = "reference_code", nullable = false, unique = true, length = 32)
    private String referenceCode;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(name = "company_name", length = 160)
    private String companyName;

    @Column(nullable = false, length = 180)
    private String email;

    @Column(nullable = false, length = 24)
    private String phone;

    @Column(name = "city_name", nullable = false, length = 80)
    private String cityName;

    @Column(name = "enquiry_type", nullable = false, length = 48)
    private String enquiryType;

    @Column(name = "plot_size_sqft", length = 60)
    private String plotSizeSqft;

    @Column(name = "budget_range", length = 80)
    private String budgetRange;

    @Column(name = "requirements_text", nullable = false, columnDefinition = "TEXT")
    private String requirementsText;

    @Column(name = "preferred_contact_window", length = 80)
    private String preferredContactWindow;

    @Column(nullable = false, length = 24)
    private String status;

    @Column(name = "follow_up_notes", columnDefinition = "TEXT")
    private String followUpNotes;

    @Column(name = "requester_user_id")
    private UUID requesterUserId;

    @Column(name = "assigned_organization_id")
    private UUID assignedOrganizationId;

    @Column(name = "linked_project_id")
    private UUID linkedProjectId;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getReferenceCode() { return referenceCode; }
    public void setReferenceCode(String referenceCode) { this.referenceCode = referenceCode; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getCityName() { return cityName; }
    public void setCityName(String cityName) { this.cityName = cityName; }
    public String getEnquiryType() { return enquiryType; }
    public void setEnquiryType(String enquiryType) { this.enquiryType = enquiryType; }
    public String getPlotSizeSqft() { return plotSizeSqft; }
    public void setPlotSizeSqft(String plotSizeSqft) { this.plotSizeSqft = plotSizeSqft; }
    public String getBudgetRange() { return budgetRange; }
    public void setBudgetRange(String budgetRange) { this.budgetRange = budgetRange; }
    public String getRequirementsText() { return requirementsText; }
    public void setRequirementsText(String requirementsText) { this.requirementsText = requirementsText; }
    public String getPreferredContactWindow() { return preferredContactWindow; }
    public void setPreferredContactWindow(String preferredContactWindow) { this.preferredContactWindow = preferredContactWindow; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getFollowUpNotes() { return followUpNotes; }
    public void setFollowUpNotes(String followUpNotes) { this.followUpNotes = followUpNotes; }
    public UUID getRequesterUserId() { return requesterUserId; }
    public void setRequesterUserId(UUID requesterUserId) { this.requesterUserId = requesterUserId; }
    public UUID getAssignedOrganizationId() { return assignedOrganizationId; }
    public void setAssignedOrganizationId(UUID assignedOrganizationId) { this.assignedOrganizationId = assignedOrganizationId; }
    public UUID getLinkedProjectId() { return linkedProjectId; }
    public void setLinkedProjectId(UUID linkedProjectId) { this.linkedProjectId = linkedProjectId; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
