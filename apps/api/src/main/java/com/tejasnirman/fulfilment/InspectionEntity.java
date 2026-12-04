package com.tejasnirman.fulfilment;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "inspections")
public class InspectionEntity {
    @Id
    private UUID id;

    @Column(name = "delivery_id", nullable = false)
    private UUID deliveryId;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "inspector_user_id", nullable = false)
    private UUID inspectorUserId;

    @Column(nullable = false, length = 24)
    private String status;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "inspected_at", nullable = false)
    private OffsetDateTime inspectedAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getDeliveryId() { return deliveryId; }
    public void setDeliveryId(UUID deliveryId) { this.deliveryId = deliveryId; }
    public UUID getOrganizationId() { return organizationId; }
    public void setOrganizationId(UUID organizationId) { this.organizationId = organizationId; }
    public UUID getInspectorUserId() { return inspectorUserId; }
    public void setInspectorUserId(UUID inspectorUserId) { this.inspectorUserId = inspectorUserId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public OffsetDateTime getInspectedAt() { return inspectedAt; }
    public void setInspectedAt(OffsetDateTime inspectedAt) { this.inspectedAt = inspectedAt; }
}
