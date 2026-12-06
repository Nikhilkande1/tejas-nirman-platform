package com.tejasnirman.services;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "services")
public class ServiceItemEntity {
    @Id
    private UUID id;

    @Column(name = "category_id", nullable = false)
    private UUID categoryId;

    @Column(name = "subcategory_id")
    private UUID subcategoryId;

    @Column(nullable = false, unique = true, length = 160)
    private String slug;

    @Column(nullable = false, length = 180)
    private String name;

    @Column(name = "short_description", nullable = false, length = 320)
    private String shortDescription;

    @Column(name = "detailed_description", nullable = false, columnDefinition = "TEXT")
    private String detailedDescription;

    @Column(name = "image_url", nullable = false, length = 500)
    private String imageUrl;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "gallery_images_json", nullable = false, columnDefinition = "jsonb")
    private String galleryImagesJson;

    @Column(name = "service_tier", nullable = false, length = 24)
    private String serviceTier;

    @Column(name = "vastu_guidance", nullable = false, columnDefinition = "TEXT")
    private String vastuGuidance;

    @Column(name = "vedic_archeology_factor", nullable = false, columnDefinition = "TEXT")
    private String vedicArcheologyFactor;

    @Column(name = "installation_available", nullable = false)
    private boolean installationAvailable;

    @Column(name = "estimated_duration_label", nullable = false, length = 80)
    private String estimatedDurationLabel;

    @Column(name = "warranty_summary", nullable = false, length = 160)
    private String warrantySummary;

    @Column(name = "maintenance_requirements", nullable = false, length = 240)
    private String maintenanceRequirements;

    @Column(name = "indicative_price_min_inr", precision = 19, scale = 4)
    private BigDecimal indicativePriceMinInr;

    @Column(name = "indicative_price_max_inr", precision = 19, scale = 4)
    private BigDecimal indicativePriceMaxInr;

    @Column(name = "price_unit_label", nullable = false, length = 80)
    private String priceUnitLabel;

    @Column(name = "price_visible", nullable = false)
    private boolean priceVisible;

    @Column(name = "is_featured", nullable = false)
    private boolean featured;

    @Column(name = "is_sample_data", nullable = false)
    private boolean sampleData;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getCategoryId() { return categoryId; }
    public void setCategoryId(UUID categoryId) { this.categoryId = categoryId; }
    public UUID getSubcategoryId() { return subcategoryId; }
    public void setSubcategoryId(UUID subcategoryId) { this.subcategoryId = subcategoryId; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getShortDescription() { return shortDescription; }
    public void setShortDescription(String shortDescription) { this.shortDescription = shortDescription; }
    public String getDetailedDescription() { return detailedDescription; }
    public void setDetailedDescription(String detailedDescription) { this.detailedDescription = detailedDescription; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getGalleryImagesJson() { return galleryImagesJson; }
    public void setGalleryImagesJson(String galleryImagesJson) { this.galleryImagesJson = galleryImagesJson; }
    public String getServiceTier() { return serviceTier; }
    public void setServiceTier(String serviceTier) { this.serviceTier = serviceTier; }
    public String getVastuGuidance() { return vastuGuidance; }
    public void setVastuGuidance(String vastuGuidance) { this.vastuGuidance = vastuGuidance; }
    public String getVedicArcheologyFactor() { return vedicArcheologyFactor; }
    public void setVedicArcheologyFactor(String vedicArcheologyFactor) { this.vedicArcheologyFactor = vedicArcheologyFactor; }
    public boolean isInstallationAvailable() { return installationAvailable; }
    public void setInstallationAvailable(boolean installationAvailable) { this.installationAvailable = installationAvailable; }
    public String getEstimatedDurationLabel() { return estimatedDurationLabel; }
    public void setEstimatedDurationLabel(String estimatedDurationLabel) { this.estimatedDurationLabel = estimatedDurationLabel; }
    public String getWarrantySummary() { return warrantySummary; }
    public void setWarrantySummary(String warrantySummary) { this.warrantySummary = warrantySummary; }
    public String getMaintenanceRequirements() { return maintenanceRequirements; }
    public void setMaintenanceRequirements(String maintenanceRequirements) { this.maintenanceRequirements = maintenanceRequirements; }
    public BigDecimal getIndicativePriceMinInr() { return indicativePriceMinInr; }
    public void setIndicativePriceMinInr(BigDecimal indicativePriceMinInr) { this.indicativePriceMinInr = indicativePriceMinInr; }
    public BigDecimal getIndicativePriceMaxInr() { return indicativePriceMaxInr; }
    public void setIndicativePriceMaxInr(BigDecimal indicativePriceMaxInr) { this.indicativePriceMaxInr = indicativePriceMaxInr; }
    public String getPriceUnitLabel() { return priceUnitLabel; }
    public void setPriceUnitLabel(String priceUnitLabel) { this.priceUnitLabel = priceUnitLabel; }
    public boolean isPriceVisible() { return priceVisible; }
    public void setPriceVisible(boolean priceVisible) { this.priceVisible = priceVisible; }
    public boolean isFeatured() { return featured; }
    public void setFeatured(boolean featured) { this.featured = featured; }
    public boolean isSampleData() { return sampleData; }
    public void setSampleData(boolean sampleData) { this.sampleData = sampleData; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
