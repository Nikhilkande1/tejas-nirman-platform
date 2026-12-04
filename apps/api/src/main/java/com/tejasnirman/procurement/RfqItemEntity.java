package com.tejasnirman.procurement;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "rfq_items")
public class RfqItemEntity {
    @Id
    private UUID id;

    @Column(name = "rfq_id", nullable = false)
    private UUID rfqId;

    @Column(name = "boq_item_id")
    private UUID boqItemId;

    @Column(nullable = false, length = 300)
    private String description;

    @Column(name = "uom_code", nullable = false, length = 16)
    private String uomCode;

    @Column(name = "requested_qty", nullable = false, precision = 16, scale = 4)
    private BigDecimal requestedQty;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getRfqId() { return rfqId; }
    public void setRfqId(UUID rfqId) { this.rfqId = rfqId; }
    public UUID getBoqItemId() { return boqItemId; }
    public void setBoqItemId(UUID boqItemId) { this.boqItemId = boqItemId; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getUomCode() { return uomCode; }
    public void setUomCode(String uomCode) { this.uomCode = uomCode; }
    public BigDecimal getRequestedQty() { return requestedQty; }
    public void setRequestedQty(BigDecimal requestedQty) { this.requestedQty = requestedQty; }
}
