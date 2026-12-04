package com.tejasnirman.design;

import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "design_projects")
public class DesignProjectEntity {
    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "project_id")
    private UUID projectId;

    @Column(name = "owner_user_id", nullable = false)
    private UUID ownerUserId;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(name = "plot_width_mm", nullable = false)
    private int plotWidthMm;

    @Column(name = "plot_depth_mm", nullable = false)
    private int plotDepthMm;

    @Column(name = "grid_spacing_mm", nullable = false)
    private int gridSpacingMm;

    @Column(name = "snap_enabled", nullable = false)
    private boolean snapEnabled;

    @Column(name = "grid_visible", nullable = false)
    private boolean gridVisible;

    @Column(name = "schema_version", nullable = false)
    private int schemaVersion;

    @Column(name = "current_version_number", nullable = false)
    private int currentVersionNumber;

    @Column(nullable = false, length = 24)
    private String status;

    @Version
    @Column(nullable = false)
    private long version;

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
    public UUID getOwnerUserId() { return ownerUserId; }
    public void setOwnerUserId(UUID ownerUserId) { this.ownerUserId = ownerUserId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public int getPlotWidthMm() { return plotWidthMm; }
    public void setPlotWidthMm(int plotWidthMm) { this.plotWidthMm = plotWidthMm; }
    public int getPlotDepthMm() { return plotDepthMm; }
    public void setPlotDepthMm(int plotDepthMm) { this.plotDepthMm = plotDepthMm; }
    public int getGridSpacingMm() { return gridSpacingMm; }
    public void setGridSpacingMm(int gridSpacingMm) { this.gridSpacingMm = gridSpacingMm; }
    public boolean isSnapEnabled() { return snapEnabled; }
    public void setSnapEnabled(boolean snapEnabled) { this.snapEnabled = snapEnabled; }
    public boolean isGridVisible() { return gridVisible; }
    public void setGridVisible(boolean gridVisible) { this.gridVisible = gridVisible; }
    public int getSchemaVersion() { return schemaVersion; }
    public void setSchemaVersion(int schemaVersion) { this.schemaVersion = schemaVersion; }
    public int getCurrentVersionNumber() { return currentVersionNumber; }
    public void setCurrentVersionNumber(int currentVersionNumber) { this.currentVersionNumber = currentVersionNumber; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public long getVersion() { return version; }
    public void setVersion(long version) { this.version = version; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
