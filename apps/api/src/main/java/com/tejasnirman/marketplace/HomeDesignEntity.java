package com.tejasnirman.marketplace;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "home_designs")
public class HomeDesignEntity {
    @Id
    private UUID id;
    @Column(name = "style_id", nullable = false)
    private UUID styleId;
    @Column(nullable = false, unique = true, length = 120)
    private String slug;
    @Column(nullable = false, length = 180)
    private String title;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String summary;
    @Column(name = "architectural_style", nullable = false, length = 160)
    private String architecturalStyle;
    @Column(nullable = false)
    private int floors;
    @Column(nullable = false)
    private int bedrooms;
    @Column(nullable = false)
    private int bathrooms;
    @Column(name = "built_up_area_sqft", nullable = false)
    private int builtUpAreaSqft;
    @Column(name = "plot_dimensions", nullable = false, length = 100)
    private String plotDimensions;
    @Column(name = "plot_area_sq_yds", nullable = false)
    private int plotAreaSqYds;
    @Column(name = "parking_info", nullable = false, length = 160)
    private String parkingInfo;
    @Column(name = "garden_balcony_details", nullable = false, length = 240)
    private String gardenBalconyDetails;
    @Column(name = "estimated_cost_min_inr", nullable = false, precision = 16, scale = 2)
    private BigDecimal estimatedCostMinInr;
    @Column(name = "estimated_cost_max_inr", nullable = false, precision = 16, scale = 2)
    private BigDecimal estimatedCostMaxInr;
    @Column(name = "materials_overview", nullable = false, columnDefinition = "TEXT")
    private String materialsOverview;
    @Column(name = "customization_options_json", nullable = false, columnDefinition = "TEXT")
    private String customizationOptionsJson;
    @Column(name = "exterior_image_url", nullable = false, length = 500)
    private String exteriorImageUrl;
    @Column(name = "interior_images_json", nullable = false, columnDefinition = "TEXT")
    private String interiorImagesJson;
    @Column(name = "city_id")
    private UUID cityId;
    @Column(name = "has_parametric_3d_template", nullable = false)
    private boolean hasParametric3dTemplate;
    @Column(name = "parametric_template_code", length = 64)
    private String parametricTemplateCode;
    @Column(name = "is_demo", nullable = false)
    private boolean demo;
    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getStyleId() { return styleId; }
    public void setStyleId(UUID styleId) { this.styleId = styleId; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getArchitecturalStyle() { return architecturalStyle; }
    public void setArchitecturalStyle(String architecturalStyle) { this.architecturalStyle = architecturalStyle; }
    public int getFloors() { return floors; }
    public void setFloors(int floors) { this.floors = floors; }
    public int getBedrooms() { return bedrooms; }
    public void setBedrooms(int bedrooms) { this.bedrooms = bedrooms; }
    public int getBathrooms() { return bathrooms; }
    public void setBathrooms(int bathrooms) { this.bathrooms = bathrooms; }
    public int getBuiltUpAreaSqft() { return builtUpAreaSqft; }
    public void setBuiltUpAreaSqft(int builtUpAreaSqft) { this.builtUpAreaSqft = builtUpAreaSqft; }
    public String getPlotDimensions() { return plotDimensions; }
    public void setPlotDimensions(String plotDimensions) { this.plotDimensions = plotDimensions; }
    public int getPlotAreaSqYds() { return plotAreaSqYds; }
    public void setPlotAreaSqYds(int plotAreaSqYds) { this.plotAreaSqYds = plotAreaSqYds; }
    public String getParkingInfo() { return parkingInfo; }
    public void setParkingInfo(String parkingInfo) { this.parkingInfo = parkingInfo; }
    public String getGardenBalconyDetails() { return gardenBalconyDetails; }
    public void setGardenBalconyDetails(String gardenBalconyDetails) { this.gardenBalconyDetails = gardenBalconyDetails; }
    public BigDecimal getEstimatedCostMinInr() { return estimatedCostMinInr; }
    public void setEstimatedCostMinInr(BigDecimal estimatedCostMinInr) { this.estimatedCostMinInr = estimatedCostMinInr; }
    public BigDecimal getEstimatedCostMaxInr() { return estimatedCostMaxInr; }
    public void setEstimatedCostMaxInr(BigDecimal estimatedCostMaxInr) { this.estimatedCostMaxInr = estimatedCostMaxInr; }
    public String getMaterialsOverview() { return materialsOverview; }
    public void setMaterialsOverview(String materialsOverview) { this.materialsOverview = materialsOverview; }
    public String getCustomizationOptionsJson() { return customizationOptionsJson; }
    public void setCustomizationOptionsJson(String customizationOptionsJson) { this.customizationOptionsJson = customizationOptionsJson; }
    public String getExteriorImageUrl() { return exteriorImageUrl; }
    public void setExteriorImageUrl(String exteriorImageUrl) { this.exteriorImageUrl = exteriorImageUrl; }
    public String getInteriorImagesJson() { return interiorImagesJson; }
    public void setInteriorImagesJson(String interiorImagesJson) { this.interiorImagesJson = interiorImagesJson; }
    public UUID getCityId() { return cityId; }
    public void setCityId(UUID cityId) { this.cityId = cityId; }
    public boolean isHasParametric3dTemplate() { return hasParametric3dTemplate; }
    public void setHasParametric3dTemplate(boolean hasParametric3dTemplate) { this.hasParametric3dTemplate = hasParametric3dTemplate; }
    public String getParametricTemplateCode() { return parametricTemplateCode; }
    public void setParametricTemplateCode(String parametricTemplateCode) { this.parametricTemplateCode = parametricTemplateCode; }
    public boolean isDemo() { return demo; }
    public void setDemo(boolean demo) { this.demo = demo; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
