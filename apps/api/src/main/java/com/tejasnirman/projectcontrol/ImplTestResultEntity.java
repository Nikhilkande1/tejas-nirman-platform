package com.tejasnirman.projectcontrol;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "implementation_test_results")
public class ImplTestResultEntity {
    @Id
    private UUID id;

    @Column(name = "implementation_project_id", nullable = false)
    private UUID implementationProjectId;

    @Column(name = "phase_id")
    private UUID phaseId;

    @Column(name = "suite_name", nullable = false, length = 160)
    private String suiteName;

    @Column(name = "test_category", nullable = false, length = 32)
    private String testCategory;

    @Column(name = "total_cases", nullable = false)
    private int totalCases;

    @Column(name = "passed_cases", nullable = false)
    private int passedCases;

    @Column(name = "failed_cases", nullable = false)
    private int failedCases;

    @Column(name = "pending_cases", nullable = false)
    private int pendingCases;

    @Column(name = "coverage_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal coveragePercent;

    @Column(nullable = false, length = 24)
    private String status;

    @Column(name = "executed_by")
    private UUID executedBy;

    @Column(name = "executed_at", nullable = false)
    private OffsetDateTime executedAt;

    @Column(columnDefinition = "TEXT")
    private String notes;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getImplementationProjectId() { return implementationProjectId; }
    public void setImplementationProjectId(UUID implementationProjectId) { this.implementationProjectId = implementationProjectId; }
    public UUID getPhaseId() { return phaseId; }
    public void setPhaseId(UUID phaseId) { this.phaseId = phaseId; }
    public String getSuiteName() { return suiteName; }
    public void setSuiteName(String suiteName) { this.suiteName = suiteName; }
    public String getTestCategory() { return testCategory; }
    public void setTestCategory(String testCategory) { this.testCategory = testCategory; }
    public int getTotalCases() { return totalCases; }
    public void setTotalCases(int totalCases) { this.totalCases = totalCases; }
    public int getPassedCases() { return passedCases; }
    public void setPassedCases(int passedCases) { this.passedCases = passedCases; }
    public int getFailedCases() { return failedCases; }
    public void setFailedCases(int failedCases) { this.failedCases = failedCases; }
    public int getPendingCases() { return pendingCases; }
    public void setPendingCases(int pendingCases) { this.pendingCases = pendingCases; }
    public BigDecimal getCoveragePercent() { return coveragePercent; }
    public void setCoveragePercent(BigDecimal coveragePercent) { this.coveragePercent = coveragePercent; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public UUID getExecutedBy() { return executedBy; }
    public void setExecutedBy(UUID executedBy) { this.executedBy = executedBy; }
    public OffsetDateTime getExecutedAt() { return executedAt; }
    public void setExecutedAt(OffsetDateTime executedAt) { this.executedAt = executedAt; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
