package com.tejasnirman.catalog;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "price_list_items")
public class PriceListItemEntity {
    @Id
    private UUID id;

    @Column(name = "price_list_id", nullable = false)
    private UUID priceListId;

    @Column(name = "product_variant_id", nullable = false)
    private UUID productVariantId;

    @Column(name = "unit_price", nullable = false, precision = 19, scale = 4)
    private BigDecimal unitPrice;

    @Column(name = "bulk_threshold_qty", precision = 16, scale = 4)
    private BigDecimal bulkThresholdQty;

    @Column(name = "bulk_unit_price", precision = 19, scale = 4)
    private BigDecimal bulkUnitPrice;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getPriceListId() { return priceListId; }
    public void setPriceListId(UUID priceListId) { this.priceListId = priceListId; }
    public UUID getProductVariantId() { return productVariantId; }
    public void setProductVariantId(UUID productVariantId) { this.productVariantId = productVariantId; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public BigDecimal getBulkThresholdQty() { return bulkThresholdQty; }
    public void setBulkThresholdQty(BigDecimal bulkThresholdQty) { this.bulkThresholdQty = bulkThresholdQty; }
    public BigDecimal getBulkUnitPrice() { return bulkUnitPrice; }
    public void setBulkUnitPrice(BigDecimal bulkUnitPrice) { this.bulkUnitPrice = bulkUnitPrice; }
}
