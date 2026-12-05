package com.tejasnirman.marketplace;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "construction_service_offerings")
public class ConstructionServiceOfferingEntity {
    @Id
    private UUID id;
    @Column(nullable = false, unique = true, length = 100)
    private String slug;
    @Column(name = "category_code", nullable = false, length = 48)
    private String categoryCode;
    @Column(nullable = false, length = 160)
    private String title;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;
    @Column(name = "indicative_rate_label", nullable = false, length = 120)
    private String indicativeRateLabel;
    @Column(name = "image_url", nullable = false, length = 500)
    private String imageUrl;
    @Column(name = "sort_order", nullable = false)
    private int sortOrder;
    @Column(name = "is_demo", nullable = false)
    private boolean demo;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getCategoryCode() { return categoryCode; }
    public void setCategoryCode(String categoryCode) { this.categoryCode = categoryCode; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getIndicativeRateLabel() { return indicativeRateLabel; }
    public void setIndicativeRateLabel(String indicativeRateLabel) { this.indicativeRateLabel = indicativeRateLabel; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
    public boolean isDemo() { return demo; }
    public void setDemo(boolean demo) { this.demo = demo; }
}
