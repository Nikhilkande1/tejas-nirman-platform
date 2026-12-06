package com.tejasnirman.services;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "service_enquiries")
public class ServiceEnquiryEntity {
    @Id
    private UUID id;

    @Column(name = "reference_code", nullable = false, unique = true, length = 32)
    private String referenceCode;

    @Column(name = "service_id", nullable = false)
    private UUID serviceId;

    @Column(name = "project_id")
    private UUID projectId;

    @Column(name = "requester_user_id")
    private UUID requesterUserId;

    @Column(name = "assigned_supplier_id")
    private UUID assignedSupplierId;

    @Column(name = "full_name", nullable = false, length = 140)
    private String fullName;

    @Column(nullable = false, length = 180)
    private String email;

    @Column(nullable = false, length = 24)
    private String phone;

    @Column(name = "city_name", nullable = false, length = 80)
    private String cityName;

    @Column(name = "preferred_visit_date")
    private LocalDate preferredVisitDate;

    @Column(name = "enquiry_kind", nullable = false, length = 32)
    private String enquiryKind;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "configured_options_json", nullable = false, columnDefinition = "jsonb")
    private String configuredOptionsJson;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(nullable = false, length = 32)
    private String status;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getReferenceCode() { return referenceCode; }
    public void setReferenceCode(String referenceCode) { this.referenceCode = referenceCode; }
    public UUID getServiceId() { return serviceId; }
    public void setServiceId(UUID serviceId) { this.serviceId = serviceId; }
    public UUID getProjectId() { return projectId; }
    public void setProjectId(UUID projectId) { this.projectId = projectId; }
    public UUID getRequesterUserId() { return requesterUserId; }
    public void setRequesterUserId(UUID requesterUserId) { this.requesterUserId = requesterUserId; }
    public UUID getAssignedSupplierId() { return assignedSupplierId; }
    public void setAssignedSupplierId(UUID assignedSupplierId) { this.assignedSupplierId = assignedSupplierId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getCityName() { return cityName; }
    public void setCityName(String cityName) { this.cityName = cityName; }
    public LocalDate getPreferredVisitDate() { return preferredVisitDate; }
    public void setPreferredVisitDate(LocalDate preferredVisitDate) { this.preferredVisitDate = preferredVisitDate; }
    public String getEnquiryKind() { return enquiryKind; }
    public void setEnquiryKind(String enquiryKind) { this.enquiryKind = enquiryKind; }
    public String getConfiguredOptionsJson() { return configuredOptionsJson; }
    public void setConfiguredOptionsJson(String configuredOptionsJson) { this.configuredOptionsJson = configuredOptionsJson; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
