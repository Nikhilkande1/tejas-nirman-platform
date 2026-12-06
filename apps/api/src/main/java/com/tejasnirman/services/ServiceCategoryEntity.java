package com.tejasnirman.services;

import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "service_categories")
public class ServiceCategoryEntity {
    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 24)
    private String code;

    @Column(nullable = false, unique = true, length = 120)
    private String slug;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "image_url", nullable = false, length = 500)
    private String imageUrl;

    @Column(name = "icon_key", nullable = false, length = 48)
    private String iconKey;

    @Column(name = "vastu_zone", nullable = false, length = 120)
    private String vastuZone;

    @Column(name = "vedic_archeology_note", nullable = false, columnDefinition = "TEXT")
    private String vedicArcheologyNote;

    @Column(name = "cost_bucket", nullable = false, length = 48)
    private String costBucket;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    @Column(name = "is_featured", nullable = false)
    private boolean featured;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(name = "is_sample_data", nullable = false)
    private boolean sampleData;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getIconKey() { return iconKey; }
    public void setIconKey(String iconKey) { this.iconKey = iconKey; }
    public String getVastuZone() { return vastuZone; }
    public void setVastuZone(String vastuZone) { this.vastuZone = vastuZone; }
    public String getVedicArcheologyNote() { return vedicArcheologyNote; }
    public void setVedicArcheologyNote(String vedicArcheologyNote) { this.vedicArcheologyNote = vedicArcheologyNote; }
    public String getCostBucket() { return costBucket; }
    public void setCostBucket(String costBucket) { this.costBucket = costBucket; }
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
    public boolean isFeatured() { return featured; }
    public void setFeatured(boolean featured) { this.featured = featured; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public boolean isSampleData() { return sampleData; }
    public void setSampleData(boolean sampleData) { this.sampleData = sampleData; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
