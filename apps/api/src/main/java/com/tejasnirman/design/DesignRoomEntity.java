package com.tejasnirman.design;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "design_rooms")
public class DesignRoomEntity {
    @Id
    private UUID id;

    @Column(name = "design_project_id", nullable = false)
    private UUID designProjectId;

    @Column(name = "client_key", nullable = false, length = 80)
    private String clientKey;

    @Column(name = "floor_client_key", nullable = false, length = 80)
    private String floorClientKey;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(name = "room_type", nullable = false, length = 40)
    private String roomType;

    @Column(name = "x_mm", nullable = false)
    private int xMm;

    @Column(name = "z_mm", nullable = false)
    private int zMm;

    @Column(name = "width_mm", nullable = false)
    private int widthMm;

    @Column(name = "depth_mm", nullable = false)
    private int depthMm;

    @Column(name = "area_sq_mm", nullable = false)
    private long areaSqMm;

    @Column(name = "floor_material_id", nullable = false, length = 64)
    private String floorMaterialId;

    @Column(name = "wall_finish_material_id", nullable = false, length = 64)
    private String wallFinishMaterialId;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getDesignProjectId() { return designProjectId; }
    public void setDesignProjectId(UUID designProjectId) { this.designProjectId = designProjectId; }
    public String getClientKey() { return clientKey; }
    public void setClientKey(String clientKey) { this.clientKey = clientKey; }
    public String getFloorClientKey() { return floorClientKey; }
    public void setFloorClientKey(String floorClientKey) { this.floorClientKey = floorClientKey; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }
    public int getXMm() { return xMm; }
    public void setXMm(int xMm) { this.xMm = xMm; }
    public int getZMm() { return zMm; }
    public void setZMm(int zMm) { this.zMm = zMm; }
    public int getWidthMm() { return widthMm; }
    public void setWidthMm(int widthMm) { this.widthMm = widthMm; }
    public int getDepthMm() { return depthMm; }
    public void setDepthMm(int depthMm) { this.depthMm = depthMm; }
    public long getAreaSqMm() { return areaSqMm; }
    public void setAreaSqMm(long areaSqMm) { this.areaSqMm = areaSqMm; }
    public String getFloorMaterialId() { return floorMaterialId; }
    public void setFloorMaterialId(String floorMaterialId) { this.floorMaterialId = floorMaterialId; }
    public String getWallFinishMaterialId() { return wallFinishMaterialId; }
    public void setWallFinishMaterialId(String wallFinishMaterialId) { this.wallFinishMaterialId = wallFinishMaterialId; }
}
