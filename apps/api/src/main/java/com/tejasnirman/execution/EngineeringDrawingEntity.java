package com.tejasnirman.execution;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "engineering_drawings")
public class EngineeringDrawingEntity {
    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "project_id", nullable = false)
    private UUID projectId;

    @Column(name = "drawing_number", nullable = false, length = 80)
    private String drawingNumber;

    @Column(nullable = false, length = 40)
    private String discipline;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(name = "revision_code", nullable = false, length = 16)
    private String revisionCode;

    @Column(nullable = false, length = 40)
    private String status;

    @Column(name = "scale_spec", nullable = false, length = 32)
    private String scaleSpec;

    @Column(name = "engineer_name", nullable = false, length = 160)
    private String engineerName;

    @Column(name = "engineer_license_no", length = 80)
    private String engineerLicenseNo;

    @Column(name = "file_reference", length = 500)
    private String fileReference;

    @Column(name = "review_notes", columnDefinition = "TEXT")
    private String reviewNotes;

    @Column(name = "approved_by_user_id")
    private UUID approvedByUserId;

    @Column(name = "approved_at")
    private OffsetDateTime approvedAt;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getOrganizationId() { return organizationId; }
    public void setOrganizationId(UUID organizationId) { this.organizationId = organizationId; }
    public UUID getProjectId() { return projectId; }
    public void setProjectId(UUID projectId) { this.projectId = projectId; }
    public String getDrawingNumber() { return drawingNumber; }
    public void setDrawingNumber(String drawingNumber) { this.drawingNumber = drawingNumber; }
    public String getDiscipline() { return discipline; }
    public void setDiscipline(String discipline) { this.discipline = discipline; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getRevisionCode() { return revisionCode; }
    public void setRevisionCode(String revisionCode) { this.revisionCode = revisionCode; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getScaleSpec() { return scaleSpec; }
    public void setScaleSpec(String scaleSpec) { this.scaleSpec = scaleSpec; }
    public String getEngineerName() { return engineerName; }
    public void setEngineerName(String engineerName) { this.engineerName = engineerName; }
    public String getEngineerLicenseNo() { return engineerLicenseNo; }
    public void setEngineerLicenseNo(String engineerLicenseNo) { this.engineerLicenseNo = engineerLicenseNo; }
    public String getFileReference() { return fileReference; }
    public void setFileReference(String fileReference) { this.fileReference = fileReference; }
    public String getReviewNotes() { return reviewNotes; }
    public void setReviewNotes(String reviewNotes) { this.reviewNotes = reviewNotes; }
    public UUID getApprovedByUserId() { return approvedByUserId; }
    public void setApprovedByUserId(UUID approvedByUserId) { this.approvedByUserId = approvedByUserId; }
    public OffsetDateTime getApprovedAt() { return approvedAt; }
    public void setApprovedAt(OffsetDateTime approvedAt) { this.approvedAt = approvedAt; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
