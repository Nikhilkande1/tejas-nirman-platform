package com.tejasnirman.execution;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "contractor_ra_bills")
public class ContractorRaBillEntity {
    @Id
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "project_id", nullable = false)
    private UUID projectId;

    @Column(name = "bill_number", nullable = false, length = 64)
    private String billNumber;

    @Column(name = "mb_book_ref", nullable = false, length = 64)
    private String mbBookRef;

    @Column(name = "contractor_name", nullable = false, length = 180)
    private String contractorName;

    @Column(name = "work_package", nullable = false, length = 180)
    private String workPackage;

    @Column(name = "period_from", nullable = false)
    private LocalDate periodFrom;

    @Column(name = "period_to", nullable = false)
    private LocalDate periodTo;

    @Column(name = "measured_qty", nullable = false, precision = 16, scale = 4)
    private BigDecimal measuredQty;

    @Column(nullable = false, length = 32)
    private String uom;

    @Column(name = "unit_rate", nullable = false, precision = 19, scale = 4)
    private BigDecimal unitRate;

    @Column(name = "gross_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal grossAmount;

    @Column(name = "retention_pct", nullable = false, precision = 6, scale = 2)
    private BigDecimal retentionPct;

    @Column(name = "retention_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal retentionAmount;

    @Column(name = "tds_pct", nullable = false, precision = 6, scale = 2)
    private BigDecimal tdsPct;

    @Column(name = "tds_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal tdsAmount;

    @Column(name = "net_payable_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal netPayableAmount;

    @Column(nullable = false, length = 32)
    private String status;

    @Column(name = "certified_by_name", length = 160)
    private String certifiedByName;

    @Column(columnDefinition = "TEXT")
    private String remarks;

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
    public String getBillNumber() { return billNumber; }
    public void setBillNumber(String billNumber) { this.billNumber = billNumber; }
    public String getMbBookRef() { return mbBookRef; }
    public void setMbBookRef(String mbBookRef) { this.mbBookRef = mbBookRef; }
    public String getContractorName() { return contractorName; }
    public void setContractorName(String contractorName) { this.contractorName = contractorName; }
    public String getWorkPackage() { return workPackage; }
    public void setWorkPackage(String workPackage) { this.workPackage = workPackage; }
    public LocalDate getPeriodFrom() { return periodFrom; }
    public void setPeriodFrom(LocalDate periodFrom) { this.periodFrom = periodFrom; }
    public LocalDate getPeriodTo() { return periodTo; }
    public void setPeriodTo(LocalDate periodTo) { this.periodTo = periodTo; }
    public BigDecimal getMeasuredQty() { return measuredQty; }
    public void setMeasuredQty(BigDecimal measuredQty) { this.measuredQty = measuredQty; }
    public String getUom() { return uom; }
    public void setUom(String uom) { this.uom = uom; }
    public BigDecimal getUnitRate() { return unitRate; }
    public void setUnitRate(BigDecimal unitRate) { this.unitRate = unitRate; }
    public BigDecimal getGrossAmount() { return grossAmount; }
    public void setGrossAmount(BigDecimal grossAmount) { this.grossAmount = grossAmount; }
    public BigDecimal getRetentionPct() { return retentionPct; }
    public void setRetentionPct(BigDecimal retentionPct) { this.retentionPct = retentionPct; }
    public BigDecimal getRetentionAmount() { return retentionAmount; }
    public void setRetentionAmount(BigDecimal retentionAmount) { this.retentionAmount = retentionAmount; }
    public BigDecimal getTdsPct() { return tdsPct; }
    public void setTdsPct(BigDecimal tdsPct) { this.tdsPct = tdsPct; }
    public BigDecimal getTdsAmount() { return tdsAmount; }
    public void setTdsAmount(BigDecimal tdsAmount) { this.tdsAmount = tdsAmount; }
    public BigDecimal getNetPayableAmount() { return netPayableAmount; }
    public void setNetPayableAmount(BigDecimal netPayableAmount) { this.netPayableAmount = netPayableAmount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCertifiedByName() { return certifiedByName; }
    public void setCertifiedByName(String certifiedByName) { this.certifiedByName = certifiedByName; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
