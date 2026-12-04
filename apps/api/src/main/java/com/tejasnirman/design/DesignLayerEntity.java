package com.tejasnirman.design;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "design_layers")
public class DesignLayerEntity {
    @Id
    private UUID id;

    @Column(name = "design_project_id", nullable = false)
    private UUID designProjectId;

    @Column(name = "layer_key", nullable = false, length = 48)
    private String layerKey;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(name = "parent_layer_key", length = 48)
    private String parentLayerKey;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    @Column(name = "is_visible", nullable = false)
    private boolean visible;

    @Column(name = "is_locked", nullable = false)
    private boolean locked;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getDesignProjectId() { return designProjectId; }
    public void setDesignProjectId(UUID designProjectId) { this.designProjectId = designProjectId; }
    public String getLayerKey() { return layerKey; }
    public void setLayerKey(String layerKey) { this.layerKey = layerKey; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getParentLayerKey() { return parentLayerKey; }
    public void setParentLayerKey(String parentLayerKey) { this.parentLayerKey = parentLayerKey; }
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
    public boolean isVisible() { return visible; }
    public void setVisible(boolean visible) { this.visible = visible; }
    public boolean isLocked() { return locked; }
    public void setLocked(boolean locked) { this.locked = locked; }
}
