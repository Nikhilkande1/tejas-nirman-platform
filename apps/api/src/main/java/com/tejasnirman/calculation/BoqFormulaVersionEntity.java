package com.tejasnirman.calculation;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "boq_formula_versions")
public class BoqFormulaVersionEntity {
    @Id
    private UUID id;

    @Column(name = "formula_code", nullable = false, length = 64)
    private String formulaCode;

    @Column(name = "version_number", nullable = false)
    private int versionNumber;

    @Column(name = "work_category", nullable = false, length = 64)
    private String workCategory;

    @Column(name = "display_name", nullable = false, length = 160)
    private String displayName;

    @Column(name = "expression_spec", nullable = false, columnDefinition = "TEXT")
    private String expressionSpec;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "parameters_json", nullable = false, columnDefinition = "jsonb")
    private String parametersJson;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getFormulaCode() { return formulaCode; }
    public void setFormulaCode(String formulaCode) { this.formulaCode = formulaCode; }
    public int getVersionNumber() { return versionNumber; }
    public void setVersionNumber(int versionNumber) { this.versionNumber = versionNumber; }
    public String getWorkCategory() { return workCategory; }
    public void setWorkCategory(String workCategory) { this.workCategory = workCategory; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getExpressionSpec() { return expressionSpec; }
    public void setExpressionSpec(String expressionSpec) { this.expressionSpec = expressionSpec; }
    public String getParametersJson() { return parametersJson; }
    public void setParametersJson(String parametersJson) { this.parametersJson = parametersJson; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
