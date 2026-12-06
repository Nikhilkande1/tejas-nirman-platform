package com.tejasnirman.services;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "service_bom_templates")
public class ServiceBomTemplateEntity {
    @Id
    private UUID id;

    @Column(name = "service_id", nullable = false)
    private UUID serviceId;

    @Column(name = "item_code", nullable = false, length = 40)
    private String itemCode;

    @Column(name = "material_name", nullable = false, length = 180)
    private String materialName;

    @Column(name = "work_category", nullable = false, length = 64)
    private String workCategory;

    @Column(name = "unit_code", nullable = false, length = 16)
    private String unitCode;

    @Column(name = "formula_expression", nullable = false, length = 240)
    private String formulaExpression;

    @Column(name = "default_qty_per_unit", nullable = false, precision = 19, scale = 4)
    private BigDecimal defaultQtyPerUnit;

    @Column(name = "default_wastage_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal defaultWastagePercent;

    @Column(name = "default_material_rate_inr", nullable = false, precision = 19, scale = 4)
    private BigDecimal defaultMaterialRateInr;

    @Column(name = "default_labour_rate_inr", nullable = false, precision = 19, scale = 4)
    private BigDecimal defaultLabourRateInr;

    @Column(name = "default_installation_charge_inr", nullable = false, precision = 19, scale = 4)
    private BigDecimal defaultInstallationChargeInr;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getServiceId() { return serviceId; }
    public void setServiceId(UUID serviceId) { this.serviceId = serviceId; }
    public String getItemCode() { return itemCode; }
    public void setItemCode(String itemCode) { this.itemCode = itemCode; }
    public String getMaterialName() { return materialName; }
    public void setMaterialName(String materialName) { this.materialName = materialName; }
    public String getWorkCategory() { return workCategory; }
    public void setWorkCategory(String workCategory) { this.workCategory = workCategory; }
    public String getUnitCode() { return unitCode; }
    public void setUnitCode(String unitCode) { this.unitCode = unitCode; }
    public String getFormulaExpression() { return formulaExpression; }
    public void setFormulaExpression(String formulaExpression) { this.formulaExpression = formulaExpression; }
    public BigDecimal getDefaultQtyPerUnit() { return defaultQtyPerUnit; }
    public void setDefaultQtyPerUnit(BigDecimal defaultQtyPerUnit) { this.defaultQtyPerUnit = defaultQtyPerUnit; }
    public BigDecimal getDefaultWastagePercent() { return defaultWastagePercent; }
    public void setDefaultWastagePercent(BigDecimal defaultWastagePercent) { this.defaultWastagePercent = defaultWastagePercent; }
    public BigDecimal getDefaultMaterialRateInr() { return defaultMaterialRateInr; }
    public void setDefaultMaterialRateInr(BigDecimal defaultMaterialRateInr) { this.defaultMaterialRateInr = defaultMaterialRateInr; }
    public BigDecimal getDefaultLabourRateInr() { return defaultLabourRateInr; }
    public void setDefaultLabourRateInr(BigDecimal defaultLabourRateInr) { this.defaultLabourRateInr = defaultLabourRateInr; }
    public BigDecimal getDefaultInstallationChargeInr() { return defaultInstallationChargeInr; }
    public void setDefaultInstallationChargeInr(BigDecimal defaultInstallationChargeInr) { this.defaultInstallationChargeInr = defaultInstallationChargeInr; }
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
}
