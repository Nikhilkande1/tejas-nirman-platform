package com.tejasnirman.calculation;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "conversion_units")
public class ConversionUnitEntity {
    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 64)
    private String code;

    @Column(nullable = false, length = 32)
    private String category;

    @Column(name = "from_unit", nullable = false, length = 24)
    private String fromUnit;

    @Column(name = "to_unit", nullable = false, length = 24)
    private String toUnit;

    @Column(nullable = false, precision = 19, scale = 8)
    private BigDecimal factor;

    @Column(name = "formula_version", nullable = false)
    private int formulaVersion;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(length = 300)
    private String notes;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getFromUnit() { return fromUnit; }
    public void setFromUnit(String fromUnit) { this.fromUnit = fromUnit; }
    public String getToUnit() { return toUnit; }
    public void setToUnit(String toUnit) { this.toUnit = toUnit; }
    public BigDecimal getFactor() { return factor; }
    public void setFactor(BigDecimal factor) { this.factor = factor; }
    public int getFormulaVersion() { return formulaVersion; }
    public void setFormulaVersion(int formulaVersion) { this.formulaVersion = formulaVersion; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
