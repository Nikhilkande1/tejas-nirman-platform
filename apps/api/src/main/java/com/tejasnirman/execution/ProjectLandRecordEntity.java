package com.tejasnirman.execution;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "project_land_records")
public class ProjectLandRecordEntity {
    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "project_id", nullable = false)
    private UUID projectId;

    @Column(name = "survey_number", nullable = false, length = 120)
    private String surveyNumber;

    @Column(name = "plot_area_sq_yards", nullable = false, precision = 12, scale = 2)
    private BigDecimal plotAreaSqYards;

    @Column(nullable = false, length = 32)
    private String facing;

    @Column(name = "zoning_type", nullable = false, length = 64)
    private String zoningType;

    @Column(name = "fsi_allowed", nullable = false, precision = 6, scale = 2)
    private BigDecimal fsiAllowed;

    @Column(name = "setback_front_m", nullable = false, precision = 6, scale = 2)
    private BigDecimal setbackFrontM;

    @Column(name = "setback_sides_m", nullable = false, precision = 6, scale = 2)
    private BigDecimal setbackSidesM;

    @Column(name = "road_width_ft", nullable = false, precision = 6, scale = 2)
    private BigDecimal roadWidthFt;

    @Column(name = "borewell_depth_ft")
    private Integer borewellDepthFt;

    @Column(name = "water_source_status", nullable = false, length = 80)
    private String waterSourceStatus;

    @Column(name = "power_connection_status", nullable = false, length = 80)
    private String powerConnectionStatus;

    @Column(name = "drainage_status", nullable = false, length = 80)
    private String drainageStatus;

    @Column(name = "flood_zone_status", nullable = false, length = 64)
    private String floodZoneStatus;

    @Column(name = "soil_type", nullable = false, length = 120)
    private String soilType;

    @Column(name = "bearing_capacity_kpa", nullable = false, precision = 10, scale = 2)
    private BigDecimal bearingCapacityKpa;

    @Column(name = "vastu_compliance_notes", columnDefinition = "TEXT")
    private String vastuComplianceNotes;

    @Column(name = "legal_title_status", nullable = false, length = 32)
    private String legalTitleStatus;

    @Column(name = "permit_authority", nullable = false, length = 80)
    private String permitAuthority;

    @Column(name = "permit_number", length = 120)
    private String permitNumber;

    @Column(name = "permit_status", nullable = false, length = 32)
    private String permitStatus;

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
    public String getSurveyNumber() { return surveyNumber; }
    public void setSurveyNumber(String surveyNumber) { this.surveyNumber = surveyNumber; }
    public BigDecimal getPlotAreaSqYards() { return plotAreaSqYards; }
    public void setPlotAreaSqYards(BigDecimal plotAreaSqYards) { this.plotAreaSqYards = plotAreaSqYards; }
    public String getFacing() { return facing; }
    public void setFacing(String facing) { this.facing = facing; }
    public String getZoningType() { return zoningType; }
    public void setZoningType(String zoningType) { this.zoningType = zoningType; }
    public BigDecimal getFsiAllowed() { return fsiAllowed; }
    public void setFsiAllowed(BigDecimal fsiAllowed) { this.fsiAllowed = fsiAllowed; }
    public BigDecimal getSetbackFrontM() { return setbackFrontM; }
    public void setSetbackFrontM(BigDecimal setbackFrontM) { this.setbackFrontM = setbackFrontM; }
    public BigDecimal getSetbackSidesM() { return setbackSidesM; }
    public void setSetbackSidesM(BigDecimal setbackSidesM) { this.setbackSidesM = setbackSidesM; }
    public BigDecimal getRoadWidthFt() { return roadWidthFt; }
    public void setRoadWidthFt(BigDecimal roadWidthFt) { this.roadWidthFt = roadWidthFt; }
    public Integer getBorewellDepthFt() { return borewellDepthFt; }
    public void setBorewellDepthFt(Integer borewellDepthFt) { this.borewellDepthFt = borewellDepthFt; }
    public String getWaterSourceStatus() { return waterSourceStatus; }
    public void setWaterSourceStatus(String waterSourceStatus) { this.waterSourceStatus = waterSourceStatus; }
    public String getPowerConnectionStatus() { return powerConnectionStatus; }
    public void setPowerConnectionStatus(String powerConnectionStatus) { this.powerConnectionStatus = powerConnectionStatus; }
    public String getDrainageStatus() { return drainageStatus; }
    public void setDrainageStatus(String drainageStatus) { this.drainageStatus = drainageStatus; }
    public String getFloodZoneStatus() { return floodZoneStatus; }
    public void setFloodZoneStatus(String floodZoneStatus) { this.floodZoneStatus = floodZoneStatus; }
    public String getSoilType() { return soilType; }
    public void setSoilType(String soilType) { this.soilType = soilType; }
    public BigDecimal getBearingCapacityKpa() { return bearingCapacityKpa; }
    public void setBearingCapacityKpa(BigDecimal bearingCapacityKpa) { this.bearingCapacityKpa = bearingCapacityKpa; }
    public String getVastuComplianceNotes() { return vastuComplianceNotes; }
    public void setVastuComplianceNotes(String vastuComplianceNotes) { this.vastuComplianceNotes = vastuComplianceNotes; }
    public String getLegalTitleStatus() { return legalTitleStatus; }
    public void setLegalTitleStatus(String legalTitleStatus) { this.legalTitleStatus = legalTitleStatus; }
    public String getPermitAuthority() { return permitAuthority; }
    public void setPermitAuthority(String permitAuthority) { this.permitAuthority = permitAuthority; }
    public String getPermitNumber() { return permitNumber; }
    public void setPermitNumber(String permitNumber) { this.permitNumber = permitNumber; }
    public String getPermitStatus() { return permitStatus; }
    public void setPermitStatus(String permitStatus) { this.permitStatus = permitStatus; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
