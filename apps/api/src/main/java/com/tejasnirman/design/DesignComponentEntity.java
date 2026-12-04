package com.tejasnirman.design;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "design_components")
public class DesignComponentEntity {
    @Id
    private UUID id;

    @Column(name = "design_project_id", nullable = false)
    private UUID designProjectId;

    @Column(name = "client_key", nullable = false, length = 80)
    private String clientKey;

    @Column(name = "floor_client_key", nullable = false, length = 80)
    private String floorClientKey;

    @Column(name = "layer_key", nullable = false, length = 48)
    private String layerKey;

    @Column(name = "component_type", nullable = false, length = 40)
    private String componentType;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(name = "pos_x_mm", nullable = false)
    private int posXMm;

    @Column(name = "pos_y_mm", nullable = false)
    private int posYMm;

    @Column(name = "pos_z_mm", nullable = false)
    private int posZMm;

    @Column(name = "rot_x_deg", nullable = false, precision = 8, scale = 2)
    private BigDecimal rotXDeg;

    @Column(name = "rot_y_deg", nullable = false, precision = 8, scale = 2)
    private BigDecimal rotYDeg;

    @Column(name = "rot_z_deg", nullable = false, precision = 8, scale = 2)
    private BigDecimal rotZDeg;

    @Column(name = "width_mm", nullable = false)
    private int widthMm;

    @Column(name = "height_mm", nullable = false)
    private int heightMm;

    @Column(name = "depth_mm", nullable = false)
    private int depthMm;

    @Column(name = "material_id", nullable = false, length = 64)
    private String materialId;

    @Column(name = "is_visible", nullable = false)
    private boolean visible;

    @Column(name = "is_locked", nullable = false)
    private boolean locked;

    @Column(name = "schema_version", nullable = false)
    private int schemaVersion;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "constraints_json", columnDefinition = "jsonb")
    private String constraintsJson;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "quantity_metadata_json", columnDefinition = "jsonb")
    private String quantityMetadataJson;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getDesignProjectId() { return designProjectId; }
    public void setDesignProjectId(UUID designProjectId) { this.designProjectId = designProjectId; }
    public String getClientKey() { return clientKey; }
    public void setClientKey(String clientKey) { this.clientKey = clientKey; }
    public String getFloorClientKey() { return floorClientKey; }
    public void setFloorClientKey(String floorClientKey) { this.floorClientKey = floorClientKey; }
    public String getLayerKey() { return layerKey; }
    public void setLayerKey(String layerKey) { this.layerKey = layerKey; }
    public String getComponentType() { return componentType; }
    public void setComponentType(String componentType) { this.componentType = componentType; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getPosXMm() { return posXMm; }
    public void setPosXMm(int posXMm) { this.posXMm = posXMm; }
    public int getPosYMm() { return posYMm; }
    public void setPosYMm(int posYMm) { this.posYMm = posYMm; }
    public int getPosZMm() { return posZMm; }
    public void setPosZMm(int posZMm) { this.posZMm = posZMm; }
    public BigDecimal getRotXDeg() { return rotXDeg; }
    public void setRotXDeg(BigDecimal rotXDeg) { this.rotXDeg = rotXDeg; }
    public BigDecimal getRotYDeg() { return rotYDeg; }
    public void setRotYDeg(BigDecimal rotYDeg) { this.rotYDeg = rotYDeg; }
    public BigDecimal getRotZDeg() { return rotZDeg; }
    public void setRotZDeg(BigDecimal rotZDeg) { this.rotZDeg = rotZDeg; }
    public int getWidthMm() { return widthMm; }
    public void setWidthMm(int widthMm) { this.widthMm = widthMm; }
    public int getHeightMm() { return heightMm; }
    public void setHeightMm(int heightMm) { this.heightMm = heightMm; }
    public int getDepthMm() { return depthMm; }
    public void setDepthMm(int depthMm) { this.depthMm = depthMm; }
    public String getMaterialId() { return materialId; }
    public void setMaterialId(String materialId) { this.materialId = materialId; }
    public boolean isVisible() { return visible; }
    public void setVisible(boolean visible) { this.visible = visible; }
    public boolean isLocked() { return locked; }
    public void setLocked(boolean locked) { this.locked = locked; }
    public int getSchemaVersion() { return schemaVersion; }
    public void setSchemaVersion(int schemaVersion) { this.schemaVersion = schemaVersion; }
    public String getConstraintsJson() { return constraintsJson; }
    public void setConstraintsJson(String constraintsJson) { this.constraintsJson = constraintsJson; }
    public String getQuantityMetadataJson() { return quantityMetadataJson; }
    public void setQuantityMetadataJson(String quantityMetadataJson) { this.quantityMetadataJson = quantityMetadataJson; }
}
