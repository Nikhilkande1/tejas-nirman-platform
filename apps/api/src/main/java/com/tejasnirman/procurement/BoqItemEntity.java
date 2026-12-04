package com.tejasnirman.procurement;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "boq_items")
public class BoqItemEntity {
    @Id
    private UUID id;

    @Column(name = "boq_section_id", nullable = false)
    private UUID boqSectionId;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "item_code", nullable = false, length = 40)
    private String itemCode;

    @Column(nullable = false, length = 300)
    private String description;

    @Column(name = "category_id", nullable = false)
    private UUID categoryId;

    @Column(name = "uom_code", nullable = false, length = 16)
    private String uomCode;

    @Column(name = "estimated_qty", nullable = false, precision = 16, scale = 4)
    private BigDecimal estimatedQty;

    @Column(name = "wastage_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal wastagePercent;

    @Column(name = "target_unit_rate", nullable = false, precision = 19, scale = 4)
    private BigDecimal targetUnitRate;

    @Column(name = "is_estimate", nullable = false)
    private boolean estimate;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getBoqSectionId() { return boqSectionId; }
    public void setBoqSectionId(UUID boqSectionId) { this.boqSectionId = boqSectionId; }
    public UUID getOrganizationId() { return organizationId; }
    public void setOrganizationId(UUID organizationId) { this.organizationId = organizationId; }
    public String getItemCode() { return itemCode; }
    public void setItemCode(String itemCode) { this.itemCode = itemCode; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public UUID getCategoryId() { return categoryId; }
    public void setCategoryId(UUID categoryId) { this.categoryId = categoryId; }
    public String getUomCode() { return uomCode; }
    public void setUomCode(String uomCode) { this.uomCode = uomCode; }
    public BigDecimal getEstimatedQty() { return estimatedQty; }
    public void setEstimatedQty(BigDecimal estimatedQty) { this.estimatedQty = estimatedQty; }
    public BigDecimal getWastagePercent() { return wastagePercent; }
    public void setWastagePercent(BigDecimal wastagePercent) { this.wastagePercent = wastagePercent; }
    public BigDecimal getTargetUnitRate() { return targetUnitRate; }
    public void setTargetUnitRate(BigDecimal targetUnitRate) { this.targetUnitRate = targetUnitRate; }
    public boolean isEstimate() { return estimate; }
    public void setEstimate(boolean estimate) { this.estimate = estimate; }
}
