package com.tejasnirman.calculation;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "masonry_unit_specs")
public class MasonryUnitSpecEntity {
    @Id
    private UUID id;

    @Column(name = "spec_code", nullable = false, unique = true, length = 64)
    private String specCode;

    @Column(name = "material_type", nullable = false, length = 48)
    private String materialType;

    @Column(name = "manufacturer_name", nullable = false, length = 160)
    private String manufacturerName;

    @Column(name = "display_name", nullable = false, length = 180)
    private String displayName;

    @Column(name = "length_mm", nullable = false, precision = 10, scale = 2)
    private BigDecimal lengthMm;

    @Column(name = "width_mm", nullable = false, precision = 10, scale = 2)
    private BigDecimal widthMm;

    @Column(name = "height_mm", nullable = false, precision = 10, scale = 2)
    private BigDecimal heightMm;

    @Column(name = "default_joint_mm", nullable = false, precision = 6, scale = 2)
    private BigDecimal defaultJointMm;

    @Column(name = "default_mortar_ratio", nullable = false, length = 24)
    private String defaultMortarRatio;

    @Column(name = "default_wastage_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal defaultWastagePercent;

    @Column(name = "is_sample_data", nullable = false)
    private boolean sampleData;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getSpecCode() { return specCode; }
    public void setSpecCode(String specCode) { this.specCode = specCode; }
    public String getMaterialType() { return materialType; }
    public void setMaterialType(String materialType) { this.materialType = materialType; }
    public String getManufacturerName() { return manufacturerName; }
    public void setManufacturerName(String manufacturerName) { this.manufacturerName = manufacturerName; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public BigDecimal getLengthMm() { return lengthMm; }
    public void setLengthMm(BigDecimal lengthMm) { this.lengthMm = lengthMm; }
    public BigDecimal getWidthMm() { return widthMm; }
    public void setWidthMm(BigDecimal widthMm) { this.widthMm = widthMm; }
    public BigDecimal getHeightMm() { return heightMm; }
    public void setHeightMm(BigDecimal heightMm) { this.heightMm = heightMm; }
    public BigDecimal getDefaultJointMm() { return defaultJointMm; }
    public void setDefaultJointMm(BigDecimal defaultJointMm) { this.defaultJointMm = defaultJointMm; }
    public String getDefaultMortarRatio() { return defaultMortarRatio; }
    public void setDefaultMortarRatio(String defaultMortarRatio) { this.defaultMortarRatio = defaultMortarRatio; }
    public BigDecimal getDefaultWastagePercent() { return defaultWastagePercent; }
    public void setDefaultWastagePercent(BigDecimal defaultWastagePercent) { this.defaultWastagePercent = defaultWastagePercent; }
    public boolean isSampleData() { return sampleData; }
    public void setSampleData(boolean sampleData) { this.sampleData = sampleData; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
