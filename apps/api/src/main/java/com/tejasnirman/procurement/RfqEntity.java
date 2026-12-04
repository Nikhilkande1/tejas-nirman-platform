package com.tejasnirman.procurement;

import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "rfqs")
public class RfqEntity {
    @Id
    private UUID id;

    @Column(name = "project_id", nullable = false)
    private UUID projectId;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "boq_id", nullable = false)
    private UUID boqId;

    @Column(name = "rfq_number", nullable = false, unique = true, length = 40)
    private String rfqNumber;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(name = "submission_deadline", nullable = false)
    private OffsetDateTime submissionDeadline;

    @Column(nullable = false, length = 24)
    private String status;

    @Column(name = "created_by_user_id", nullable = false)
    private UUID createdByUserId;

    @Column(name = "source_design_id")
    private UUID sourceDesignId;

    @Version
    @Column(nullable = false)
    private long version;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getProjectId() { return projectId; }
    public void setProjectId(UUID projectId) { this.projectId = projectId; }
    public UUID getOrganizationId() { return organizationId; }
    public void setOrganizationId(UUID organizationId) { this.organizationId = organizationId; }
    public UUID getBoqId() { return boqId; }
    public void setBoqId(UUID boqId) { this.boqId = boqId; }
    public String getRfqNumber() { return rfqNumber; }
    public void setRfqNumber(String rfqNumber) { this.rfqNumber = rfqNumber; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public OffsetDateTime getSubmissionDeadline() { return submissionDeadline; }
    public void setSubmissionDeadline(OffsetDateTime submissionDeadline) { this.submissionDeadline = submissionDeadline; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public UUID getCreatedByUserId() { return createdByUserId; }
    public void setCreatedByUserId(UUID createdByUserId) { this.createdByUserId = createdByUserId; }
    public UUID getSourceDesignId() { return sourceDesignId; }
    public void setSourceDesignId(UUID sourceDesignId) { this.sourceDesignId = sourceDesignId; }
    public long getVersion() { return version; }
    public void setVersion(long version) { this.version = version; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
