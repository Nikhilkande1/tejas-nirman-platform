package com.tejasnirman.services;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "service_variants")
public class ServiceVariantEntity {
    @Id
    private UUID id;

    @Column(name = "service_id", nullable = false)
    private UUID serviceId;

    @Column(name = "variant_name", nullable = false, length = 140)
    private String variantName;

    @Column(name = "size_spec", nullable = false, length = 120)
    private String sizeSpec;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "specifications_json", nullable = false, columnDefinition = "jsonb")
    private String specificationsJson;

    @Column(name = "indicative_price_inr", nullable = false, precision = 19, scale = 4)
    private BigDecimal indicativePriceInr;

    @Column(name = "unit_code", nullable = false, length = 16)
    private String unitCode;

    @Column(name = "is_sample_data", nullable = false)
    private boolean sampleData;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getServiceId() { return serviceId; }
    public void setServiceId(UUID serviceId) { this.serviceId = serviceId; }
    public String getVariantName() { return variantName; }
    public void setVariantName(String variantName) { this.variantName = variantName; }
    public String getSizeSpec() { return sizeSpec; }
    public void setSizeSpec(String sizeSpec) { this.sizeSpec = sizeSpec; }
    public String getSpecificationsJson() { return specificationsJson; }
    public void setSpecificationsJson(String specificationsJson) { this.specificationsJson = specificationsJson; }
    public BigDecimal getIndicativePriceInr() { return indicativePriceInr; }
    public void setIndicativePriceInr(BigDecimal indicativePriceInr) { this.indicativePriceInr = indicativePriceInr; }
    public String getUnitCode() { return unitCode; }
    public void setUnitCode(String unitCode) { this.unitCode = unitCode; }
    public boolean isSampleData() { return sampleData; }
    public void setSampleData(boolean sampleData) { this.sampleData = sampleData; }
}
