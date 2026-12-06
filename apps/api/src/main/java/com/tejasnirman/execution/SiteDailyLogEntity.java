package com.tejasnirman.execution;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "site_daily_logs")
public class SiteDailyLogEntity {
    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "project_id", nullable = false)
    private UUID projectId;

    @Column(name = "wbs_task_id")
    private UUID wbsTaskId;

    @Column(name = "log_date", nullable = false)
    private LocalDate logDate;

    @Column(name = "weather_condition", nullable = false, length = 64)
    private String weatherCondition;

    @Column(name = "material_name", length = 160)
    private String materialName;

    @Column(name = "consumed_qty", nullable = false, precision = 16, scale = 4)
    private BigDecimal consumedQty;

    @Column(length = 32)
    private String uom;

    @Column(name = "work_done_summary", nullable = false, columnDefinition = "TEXT")
    private String workDoneSummary;

    @Column(name = "delay_hours", nullable = false, precision = 6, scale = 2)
    private BigDecimal delayHours;

    @Column(name = "delay_cause", columnDefinition = "TEXT")
    private String delayCause;

    @Column(name = "logged_by_user_id")
    private UUID loggedByUserId;

    @Column(name = "logged_by_name", nullable = false, length = 160)
    private String loggedByName;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getOrganizationId() { return organizationId; }
    public void setOrganizationId(UUID organizationId) { this.organizationId = organizationId; }
    public UUID getProjectId() { return projectId; }
    public void setProjectId(UUID projectId) { this.projectId = projectId; }
    public UUID getWbsTaskId() { return wbsTaskId; }
    public void setWbsTaskId(UUID wbsTaskId) { this.wbsTaskId = wbsTaskId; }
    public LocalDate getLogDate() { return logDate; }
    public void setLogDate(LocalDate logDate) { this.logDate = logDate; }
    public String getWeatherCondition() { return weatherCondition; }
    public void setWeatherCondition(String weatherCondition) { this.weatherCondition = weatherCondition; }
    public String getMaterialName() { return materialName; }
    public void setMaterialName(String materialName) { this.materialName = materialName; }
    public BigDecimal getConsumedQty() { return consumedQty; }
    public void setConsumedQty(BigDecimal consumedQty) { this.consumedQty = consumedQty; }
    public String getUom() { return uom; }
    public void setUom(String uom) { this.uom = uom; }
    public String getWorkDoneSummary() { return workDoneSummary; }
    public void setWorkDoneSummary(String workDoneSummary) { this.workDoneSummary = workDoneSummary; }
    public BigDecimal getDelayHours() { return delayHours; }
    public void setDelayHours(BigDecimal delayHours) { this.delayHours = delayHours; }
    public String getDelayCause() { return delayCause; }
    public void setDelayCause(String delayCause) { this.delayCause = delayCause; }
    public UUID getLoggedByUserId() { return loggedByUserId; }
    public void setLoggedByUserId(UUID loggedByUserId) { this.loggedByUserId = loggedByUserId; }
    public String getLoggedByName() { return loggedByName; }
    public void setLoggedByName(String loggedByName) { this.loggedByName = loggedByName; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
