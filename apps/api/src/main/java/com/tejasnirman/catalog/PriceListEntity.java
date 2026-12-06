package com.tejasnirman.catalog;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "price_lists")
public class PriceListEntity {
    @Id
    private UUID id;

    @Column(name = "supplier_profile_id", nullable = false)
    private UUID supplierProfileId;

    @Column(name = "city_id")
    private UUID cityId;

    @Column(nullable = false, length = 140)
    private String name;

    @Column(name = "valid_from", nullable = false)
    private LocalDate validFrom;

    @Column(name = "valid_to")
    private LocalDate validTo;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(name = "state_code", nullable = false, length = 16)
    private String stateCode = "TG";

    @Column(name = "locality_name", length = 120)
    private String localityName;

    @Column(name = "transport_charge_per_unit", nullable = false, precision = 19, scale = 4)
    private java.math.BigDecimal transportChargePerUnit = java.math.BigDecimal.ZERO;

    @Column(name = "delivery_eta_days", nullable = false)
    private int deliveryEtaDays = 3;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getSupplierProfileId() { return supplierProfileId; }
    public void setSupplierProfileId(UUID supplierProfileId) { this.supplierProfileId = supplierProfileId; }
    public UUID getCityId() { return cityId; }
    public void setCityId(UUID cityId) { this.cityId = cityId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public LocalDate getValidFrom() { return validFrom; }
    public void setValidFrom(LocalDate validFrom) { this.validFrom = validFrom; }
    public LocalDate getValidTo() { return validTo; }
    public void setValidTo(LocalDate validTo) { this.validTo = validTo; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public String getStateCode() { return stateCode; }
    public void setStateCode(String stateCode) { this.stateCode = stateCode; }
    public String getLocalityName() { return localityName; }
    public void setLocalityName(String localityName) { this.localityName = localityName; }
    public java.math.BigDecimal getTransportChargePerUnit() { return transportChargePerUnit; }
    public void setTransportChargePerUnit(java.math.BigDecimal transportChargePerUnit) { this.transportChargePerUnit = transportChargePerUnit; }
    public int getDeliveryEtaDays() { return deliveryEtaDays; }
    public void setDeliveryEtaDays(int deliveryEtaDays) { this.deliveryEtaDays = deliveryEtaDays; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
