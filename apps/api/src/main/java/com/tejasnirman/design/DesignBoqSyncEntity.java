package com.tejasnirman.design;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "design_boq_sync_logs")
public class DesignBoqSyncEntity {
    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "design_project_id", nullable = false)
    private UUID designProjectId;

    @Column(name = "design_version_number", nullable = false)
    private int designVersionNumber;

    @Column(name = "boq_id", nullable = false)
    private UUID boqId;

    @Column(name = "boq_version_number", nullable = false)
    private int boqVersionNumber;

    @Column(name = "trigger_reason", nullable = false, length = 40)
    private String triggerReason;

    @Column(name = "is_estimate", nullable = false)
    private boolean estimate = true;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "lines_summary_json", nullable = false, columnDefinition = "jsonb")
    private String linesSummaryJson;

    @Column(name = "created_by_user_id", nullable = false)
    private UUID createdByUserId;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getOrganizationId() { return organizationId; }
    public void setOrganizationId(UUID organizationId) { this.organizationId = organizationId; }
    public UUID getDesignProjectId() { return designProjectId; }
    public void setDesignProjectId(UUID designProjectId) { this.designProjectId = designProjectId; }
    public int getDesignVersionNumber() { return designVersionNumber; }
    public void setDesignVersionNumber(int designVersionNumber) { this.designVersionNumber = designVersionNumber; }
    public UUID getBoqId() { return boqId; }
    public void setBoqId(UUID boqId) { this.boqId = boqId; }
    public int getBoqVersionNumber() { return boqVersionNumber; }
    public void setBoqVersionNumber(int boqVersionNumber) { this.boqVersionNumber = boqVersionNumber; }
    public String getTriggerReason() { return triggerReason; }
    public void setTriggerReason(String triggerReason) { this.triggerReason = triggerReason; }
    public boolean isEstimate() { return estimate; }
    public void setEstimate(boolean estimate) { this.estimate = estimate; }
    public String getLinesSummaryJson() { return linesSummaryJson; }
    public void setLinesSummaryJson(String linesSummaryJson) { this.linesSummaryJson = linesSummaryJson; }
    public UUID getCreatedByUserId() { return createdByUserId; }
    public void setCreatedByUserId(UUID createdByUserId) { this.createdByUserId = createdByUserId; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
