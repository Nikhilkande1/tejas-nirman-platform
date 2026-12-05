package com.tejasnirman.calculation;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "material_consumption_rules")
public class MaterialConsumptionRuleEntity {
    @Id
    private UUID id;

    @Column(name = "rule_code", nullable = false, unique = true, length = 64)
    private String ruleCode;

    @Column(name = "work_category", nullable = false, length = 64)
    private String workCategory;

    @Column(name = "material_name", nullable = false, length = 160)
    private String materialName;

    @Column(nullable = false, length = 240)
    private String specification;

    @Column(name = "unit_code", nullable = false, length = 16)
    private String unitCode;

    @Column(name = "consumption_factor", nullable = false, precision = 19, scale = 6)
    private BigDecimal consumptionFactor;

    @Column(name = "wastage_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal wastagePercent;

    @Column(name = "formula_version_id")
    private UUID formulaVersionId;

    @Column(name = "is_indicative", nullable = false)
    private boolean indicative;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(length = 300)
    private String notes;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getRuleCode() { return ruleCode; }
    public void setRuleCode(String ruleCode) { this.ruleCode = ruleCode; }
    public String getWorkCategory() { return workCategory; }
    public void setWorkCategory(String workCategory) { this.workCategory = workCategory; }
    public String getMaterialName() { return materialName; }
    public void setMaterialName(String materialName) { this.materialName = materialName; }
    public String getSpecification() { return specification; }
    public void setSpecification(String specification) { this.specification = specification; }
    public String getUnitCode() { return unitCode; }
    public void setUnitCode(String unitCode) { this.unitCode = unitCode; }
    public BigDecimal getConsumptionFactor() { return consumptionFactor; }
    public void setConsumptionFactor(BigDecimal consumptionFactor) { this.consumptionFactor = consumptionFactor; }
    public BigDecimal getWastagePercent() { return wastagePercent; }
    public void setWastagePercent(BigDecimal wastagePercent) { this.wastagePercent = wastagePercent; }
    public UUID getFormulaVersionId() { return formulaVersionId; }
    public void setFormulaVersionId(UUID formulaVersionId) { this.formulaVersionId = formulaVersionId; }
    public boolean isIndicative() { return indicative; }
    public void setIndicative(boolean indicative) { this.indicative = indicative; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
