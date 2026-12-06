package com.tejasnirman.services;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "project_service_selections")
public class ProjectServiceSelectionEntity {
    @Id
    private UUID id;

    @Column(name = "project_id", nullable = false)
    private UUID projectId;

    @Column(name = "organization_id")
    private UUID organizationId;

    @Column(name = "customer_user_id")
    private UUID customerUserId;

    @Column(name = "service_id", nullable = false)
    private UUID serviceId;

    @Column(name = "service_variant_id")
    private UUID serviceVariantId;

    @Column(name = "selected_supplier_id")
    private UUID selectedSupplierId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "configured_dimensions_json", nullable = false, columnDefinition = "jsonb")
    private String configuredDimensionsJson;

    @Column(nullable = false, precision = 16, scale = 4)
    private BigDecimal quantity;

    @Column(name = "estimated_material_cost_inr", nullable = false, precision = 19, scale = 4)
    private BigDecimal estimatedMaterialCostInr;

    @Column(name = "estimated_installation_cost_inr", nullable = false, precision = 19, scale = 4)
    private BigDecimal estimatedInstallationCostInr;

    @Column(name = "estimated_total_cost_inr", nullable = false, precision = 19, scale = 4)
    private BigDecimal estimatedTotalCostInr;

    @Column(name = "cost_bucket", nullable = false, length = 48)
    private String costBucket;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getProjectId() { return projectId; }
    public void setProjectId(UUID projectId) { this.projectId = projectId; }
    public UUID getOrganizationId() { return organizationId; }
    public void setOrganizationId(UUID organizationId) { this.organizationId = organizationId; }
    public UUID getCustomerUserId() { return customerUserId; }
    public void setCustomerUserId(UUID customerUserId) { this.customerUserId = customerUserId; }
    public UUID getServiceId() { return serviceId; }
    public void setServiceId(UUID serviceId) { this.serviceId = serviceId; }
    public UUID getServiceVariantId() { return serviceVariantId; }
    public void setServiceVariantId(UUID serviceVariantId) { this.serviceVariantId = serviceVariantId; }
    public UUID getSelectedSupplierId() { return selectedSupplierId; }
    public void setSelectedSupplierId(UUID selectedSupplierId) { this.selectedSupplierId = selectedSupplierId; }
    public String getConfiguredDimensionsJson() { return configuredDimensionsJson; }
    public void setConfiguredDimensionsJson(String configuredDimensionsJson) { this.configuredDimensionsJson = configuredDimensionsJson; }
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
    public BigDecimal getEstimatedMaterialCostInr() { return estimatedMaterialCostInr; }
    public void setEstimatedMaterialCostInr(BigDecimal estimatedMaterialCostInr) { this.estimatedMaterialCostInr = estimatedMaterialCostInr; }
    public BigDecimal getEstimatedInstallationCostInr() { return estimatedInstallationCostInr; }
    public void setEstimatedInstallationCostInr(BigDecimal estimatedInstallationCostInr) { this.estimatedInstallationCostInr = estimatedInstallationCostInr; }
    public BigDecimal getEstimatedTotalCostInr() { return estimatedTotalCostInr; }
    public void setEstimatedTotalCostInr(BigDecimal estimatedTotalCostInr) { this.estimatedTotalCostInr = estimatedTotalCostInr; }
    public String getCostBucket() { return costBucket; }
    public void setCostBucket(String costBucket) { this.costBucket = costBucket; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
