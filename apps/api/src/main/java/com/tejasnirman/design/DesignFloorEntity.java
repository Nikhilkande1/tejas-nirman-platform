package com.tejasnirman.design;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "design_floors")
public class DesignFloorEntity {
    @Id
    private UUID id;

    @Column(name = "design_project_id", nullable = false)
    private UUID designProjectId;

    @Column(name = "client_key", nullable = false, length = 80)
    private String clientKey;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(name = "level_index", nullable = false)
    private int levelIndex;

    @Column(name = "elevation_mm", nullable = false)
    private int elevationMm;

    @Column(name = "floor_to_floor_height_mm", nullable = false)
    private int floorToFloorHeightMm;

    @Column(name = "slab_thickness_mm", nullable = false)
    private int slabThicknessMm;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getDesignProjectId() { return designProjectId; }
    public void setDesignProjectId(UUID designProjectId) { this.designProjectId = designProjectId; }
    public String getClientKey() { return clientKey; }
    public void setClientKey(String clientKey) { this.clientKey = clientKey; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getLevelIndex() { return levelIndex; }
    public void setLevelIndex(int levelIndex) { this.levelIndex = levelIndex; }
    public int getElevationMm() { return elevationMm; }
    public void setElevationMm(int elevationMm) { this.elevationMm = elevationMm; }
    public int getFloorToFloorHeightMm() { return floorToFloorHeightMm; }
    public void setFloorToFloorHeightMm(int floorToFloorHeightMm) { this.floorToFloorHeightMm = floorToFloorHeightMm; }
    public int getSlabThicknessMm() { return slabThicknessMm; }
    public void setSlabThicknessMm(int slabThicknessMm) { this.slabThicknessMm = slabThicknessMm; }
}
