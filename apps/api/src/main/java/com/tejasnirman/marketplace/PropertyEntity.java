package com.tejasnirman.marketplace;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "properties")
public class PropertyEntity {
    @Id
    private UUID id;
    @Column(nullable = false, unique = true, length = 120)
    private String slug;
    @Column(nullable = false, length = 180)
    private String title;
    @Column(name = "listing_mode", nullable = false, length = 16)
    private String listingMode;
    @Column(name = "property_type", nullable = false, length = 32)
    private String propertyType;
    @Column(name = "city_id", nullable = false)
    private UUID cityId;
    @Column(nullable = false, length = 140)
    private String locality;
    @Column(name = "address_summary", nullable = false, length = 260)
    private String addressSummary;
    @Column(name = "price_inr", nullable = false, precision = 16, scale = 2)
    private BigDecimal priceInr;
    @Column(name = "monthly_rent_inr", precision = 14, scale = 2)
    private BigDecimal monthlyRentInr;
    @Column(name = "area_sqft", nullable = false)
    private int areaSqft;
    @Column(name = "plot_area_sq_yds")
    private Integer plotAreaSqYds;
    @Column(nullable = false)
    private int bedrooms;
    @Column(nullable = false)
    private int bathrooms;
    @Column(length = 32)
    private String facing;
    @Column(name = "verification_status", nullable = false, length = 32)
    private String verificationStatus;
    @Column(name = "primary_image_url", nullable = false, length = 500)
    private String primaryImageUrl;
    @Column(name = "gallery_images_json", nullable = false, columnDefinition = "TEXT")
    private String galleryImagesJson;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String highlights;
    @Column(name = "listed_by_org_id")
    private UUID listedByOrgId;
    @Column(name = "is_demo", nullable = false)
    private boolean demo;
    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getListingMode() { return listingMode; }
    public void setListingMode(String listingMode) { this.listingMode = listingMode; }
    public String getPropertyType() { return propertyType; }
    public void setPropertyType(String propertyType) { this.propertyType = propertyType; }
    public UUID getCityId() { return cityId; }
    public void setCityId(UUID cityId) { this.cityId = cityId; }
    public String getLocality() { return locality; }
    public void setLocality(String locality) { this.locality = locality; }
    public String getAddressSummary() { return addressSummary; }
    public void setAddressSummary(String addressSummary) { this.addressSummary = addressSummary; }
    public BigDecimal getPriceInr() { return priceInr; }
    public void setPriceInr(BigDecimal priceInr) { this.priceInr = priceInr; }
    public BigDecimal getMonthlyRentInr() { return monthlyRentInr; }
    public void setMonthlyRentInr(BigDecimal monthlyRentInr) { this.monthlyRentInr = monthlyRentInr; }
    public int getAreaSqft() { return areaSqft; }
    public void setAreaSqft(int areaSqft) { this.areaSqft = areaSqft; }
    public Integer getPlotAreaSqYds() { return plotAreaSqYds; }
    public void setPlotAreaSqYds(Integer plotAreaSqYds) { this.plotAreaSqYds = plotAreaSqYds; }
    public int getBedrooms() { return bedrooms; }
    public void setBedrooms(int bedrooms) { this.bedrooms = bedrooms; }
    public int getBathrooms() { return bathrooms; }
    public void setBathrooms(int bathrooms) { this.bathrooms = bathrooms; }
    public String getFacing() { return facing; }
    public void setFacing(String facing) { this.facing = facing; }
    public String getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(String verificationStatus) { this.verificationStatus = verificationStatus; }
    public String getPrimaryImageUrl() { return primaryImageUrl; }
    public void setPrimaryImageUrl(String primaryImageUrl) { this.primaryImageUrl = primaryImageUrl; }
    public String getGalleryImagesJson() { return galleryImagesJson; }
    public void setGalleryImagesJson(String galleryImagesJson) { this.galleryImagesJson = galleryImagesJson; }
    public String getHighlights() { return highlights; }
    public void setHighlights(String highlights) { this.highlights = highlights; }
    public UUID getListedByOrgId() { return listedByOrgId; }
    public void setListedByOrgId(UUID listedByOrgId) { this.listedByOrgId = listedByOrgId; }
    public boolean isDemo() { return demo; }
    public void setDemo(boolean demo) { this.demo = demo; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
