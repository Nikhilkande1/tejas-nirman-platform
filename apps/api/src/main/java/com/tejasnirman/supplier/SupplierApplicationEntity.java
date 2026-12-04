package com.tejasnirman.supplier;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "supplier_applications")
public class SupplierApplicationEntity {
    @Id
    private UUID id;

    @Column(name = "supplier_profile_id", nullable = false)
    private UUID supplierProfileId;

    @Column(name = "version_num", nullable = false)
    private int versionNum;

    @Column(nullable = false, length = 32)
    private String status;

    @Column(name = "submitted_by_user_id", nullable = false)
    private UUID submittedByUserId;

    @Column(name = "submitted_at", nullable = false)
    private OffsetDateTime submittedAt;

    @Column(name = "summary_notes", columnDefinition = "TEXT")
    private String summaryNotes;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getSupplierProfileId() { return supplierProfileId; }
    public void setSupplierProfileId(UUID supplierProfileId) { this.supplierProfileId = supplierProfileId; }
    public int getVersionNum() { return versionNum; }
    public void setVersionNum(int versionNum) { this.versionNum = versionNum; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public UUID getSubmittedByUserId() { return submittedByUserId; }
    public void setSubmittedByUserId(UUID submittedByUserId) { this.submittedByUserId = submittedByUserId; }
    public OffsetDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(OffsetDateTime submittedAt) { this.submittedAt = submittedAt; }
    public String getSummaryNotes() { return summaryNotes; }
    public void setSummaryNotes(String summaryNotes) { this.summaryNotes = summaryNotes; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
