package com.tejasnirman.marketplace;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "home_design_styles")
public class HomeDesignStyleEntity {
    @Id
    private UUID id;
    @Column(nullable = false, unique = true, length = 100)
    private String slug;
    @Column(nullable = false, length = 160)
    private String name;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;
    @Column(name = "characteristics_json", nullable = false, columnDefinition = "TEXT")
    private String characteristicsJson;
    @Column(name = "typical_plot_dimensions", nullable = false, length = 100)
    private String typicalPlotDimensions;
    @Column(name = "typical_builtup_area_sqft", nullable = false)
    private int typicalBuiltupAreaSqft;
    @Column(name = "indicative_cost_min_inr", nullable = false, precision = 16, scale = 2)
    private BigDecimal indicativeCostMinInr;
    @Column(name = "indicative_cost_max_inr", nullable = false, precision = 16, scale = 2)
    private BigDecimal indicativeCostMaxInr;
    @Column(name = "hero_image_url", nullable = false, length = 500)
    private String heroImageUrl;
    @Column(name = "sort_order", nullable = false)
    private int sortOrder;
    @Column(name = "is_demo", nullable = false)
    private boolean demo;
    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCharacteristicsJson() { return characteristicsJson; }
    public void setCharacteristicsJson(String characteristicsJson) { this.characteristicsJson = characteristicsJson; }
    public String getTypicalPlotDimensions() { return typicalPlotDimensions; }
    public void setTypicalPlotDimensions(String typicalPlotDimensions) { this.typicalPlotDimensions = typicalPlotDimensions; }
    public int getTypicalBuiltupAreaSqft() { return typicalBuiltupAreaSqft; }
    public void setTypicalBuiltupAreaSqft(int typicalBuiltupAreaSqft) { this.typicalBuiltupAreaSqft = typicalBuiltupAreaSqft; }
    public BigDecimal getIndicativeCostMinInr() { return indicativeCostMinInr; }
    public void setIndicativeCostMinInr(BigDecimal indicativeCostMinInr) { this.indicativeCostMinInr = indicativeCostMinInr; }
    public BigDecimal getIndicativeCostMaxInr() { return indicativeCostMaxInr; }
    public void setIndicativeCostMaxInr(BigDecimal indicativeCostMaxInr) { this.indicativeCostMaxInr = indicativeCostMaxInr; }
    public String getHeroImageUrl() { return heroImageUrl; }
    public void setHeroImageUrl(String heroImageUrl) { this.heroImageUrl = heroImageUrl; }
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
    public boolean isDemo() { return demo; }
    public void setDemo(boolean demo) { this.demo = demo; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
