package com.tejasnirman.execution;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "workforce_logs")
public class WorkforceLogEntity {
    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "project_id", nullable = false)
    private UUID projectId;

    @Column(name = "log_date", nullable = false)
    private LocalDate logDate;

    @Column(name = "trade_role", nullable = false, length = 40)
    private String tradeRole;

    @Column(name = "worker_count", nullable = false)
    private int workerCount;

    @Column(name = "shift_hours", nullable = false, precision = 5, scale = 2)
    private BigDecimal shiftHours;

    @Column(name = "daily_wage_rate", nullable = false, precision = 12, scale = 2)
    private BigDecimal dailyWageRate;

    @Column(name = "total_wage_cost", nullable = false, precision = 16, scale = 2)
    private BigDecimal totalWageCost;

    @Column(name = "contractor_name", nullable = false, length = 160)
    private String contractorName;

    @Column(name = "ppe_compliance_ok", nullable = false)
    private boolean ppeComplianceOk;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getOrganizationId() { return organizationId; }
    public void setOrganizationId(UUID organizationId) { this.organizationId = organizationId; }
    public UUID getProjectId() { return projectId; }
    public void setProjectId(UUID projectId) { this.projectId = projectId; }
    public LocalDate getLogDate() { return logDate; }
    public void setLogDate(LocalDate logDate) { this.logDate = logDate; }
    public String getTradeRole() { return tradeRole; }
    public void setTradeRole(String tradeRole) { this.tradeRole = tradeRole; }
    public int getWorkerCount() { return workerCount; }
    public void setWorkerCount(int workerCount) { this.workerCount = workerCount; }
    public BigDecimal getShiftHours() { return shiftHours; }
    public void setShiftHours(BigDecimal shiftHours) { this.shiftHours = shiftHours; }
    public BigDecimal getDailyWageRate() { return dailyWageRate; }
    public void setDailyWageRate(BigDecimal dailyWageRate) { this.dailyWageRate = dailyWageRate; }
    public BigDecimal getTotalWageCost() { return totalWageCost; }
    public void setTotalWageCost(BigDecimal totalWageCost) { this.totalWageCost = totalWageCost; }
    public String getContractorName() { return contractorName; }
    public void setContractorName(String contractorName) { this.contractorName = contractorName; }
    public boolean isPpeComplianceOk() { return ppeComplianceOk; }
    public void setPpeComplianceOk(boolean ppeComplianceOk) { this.ppeComplianceOk = ppeComplianceOk; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
