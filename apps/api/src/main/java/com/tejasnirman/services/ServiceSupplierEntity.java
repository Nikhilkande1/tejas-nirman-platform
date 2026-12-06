package com.tejasnirman.services;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "service_suppliers")
public class ServiceSupplierEntity {
    @Id
    private UUID id;

    @Column(name = "service_id", nullable = false)
    private UUID serviceId;

    @Column(name = "supplier_profile_id")
    private UUID supplierProfileId;

    @Column(name = "business_profile_id")
    private UUID businessProfileId;

    @Column(name = "supplier_display_name", nullable = false, length = 180)
    private String supplierDisplayName;

    @Column(name = "brand_name", nullable = false, length = 120)
    private String brandName;

    @Column(name = "manufacturer_name", nullable = false, length = 160)
    private String manufacturerName;

    @Column(name = "service_city", nullable = false, length = 80)
    private String serviceCity;

    @Column(name = "unit_price_inr", nullable = false, precision = 19, scale = 4)
    private BigDecimal unitPriceInr;

    @Column(name = "installation_charge_inr", nullable = false, precision = 19, scale = 4)
    private BigDecimal installationChargeInr;

    @Column(name = "delivery_charge_inr", nullable = false, precision = 19, scale = 4)
    private BigDecimal deliveryChargeInr;

    @Column(name = "gst_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal gstRate;

    @Column(name = "lead_time_days", nullable = false)
    private int leadTimeDays;

    @Column(name = "warranty_years", nullable = false)
    private int warrantyYears;

    @Column(name = "is_sample_data", nullable = false)
    private boolean sampleData;

    @Column(name = "is_verified", nullable = false)
    private boolean verified;

    @Column(nullable = false)
    private boolean active;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getServiceId() { return serviceId; }
    public void setServiceId(UUID serviceId) { this.serviceId = serviceId; }
    public UUID getSupplierProfileId() { return supplierProfileId; }
    public void setSupplierProfileId(UUID supplierProfileId) { this.supplierProfileId = supplierProfileId; }
    public UUID getBusinessProfileId() { return businessProfileId; }
    public void setBusinessProfileId(UUID businessProfileId) { this.businessProfileId = businessProfileId; }
    public String getSupplierDisplayName() { return supplierDisplayName; }
    public void setSupplierDisplayName(String supplierDisplayName) { this.supplierDisplayName = supplierDisplayName; }
    public String getBrandName() { return brandName; }
    public void setBrandName(String brandName) { this.brandName = brandName; }
    public String getManufacturerName() { return manufacturerName; }
    public void setManufacturerName(String manufacturerName) { this.manufacturerName = manufacturerName; }
    public String getServiceCity() { return serviceCity; }
    public void setServiceCity(String serviceCity) { this.serviceCity = serviceCity; }
    public BigDecimal getUnitPriceInr() { return unitPriceInr; }
    public void setUnitPriceInr(BigDecimal unitPriceInr) { this.unitPriceInr = unitPriceInr; }
    public BigDecimal getInstallationChargeInr() { return installationChargeInr; }
    public void setInstallationChargeInr(BigDecimal installationChargeInr) { this.installationChargeInr = installationChargeInr; }
    public BigDecimal getDeliveryChargeInr() { return deliveryChargeInr; }
    public void setDeliveryChargeInr(BigDecimal deliveryChargeInr) { this.deliveryChargeInr = deliveryChargeInr; }
    public BigDecimal getGstRate() { return gstRate; }
    public void setGstRate(BigDecimal gstRate) { this.gstRate = gstRate; }
    public int getLeadTimeDays() { return leadTimeDays; }
    public void setLeadTimeDays(int leadTimeDays) { this.leadTimeDays = leadTimeDays; }
    public int getWarrantyYears() { return warrantyYears; }
    public void setWarrantyYears(int warrantyYears) { this.warrantyYears = warrantyYears; }
    public boolean isSampleData() { return sampleData; }
    public void setSampleData(boolean sampleData) { this.sampleData = sampleData; }
    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
