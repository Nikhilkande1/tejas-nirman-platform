package com.tejasnirman.catalog;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "categories")
public class CategoryEntity {
    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 80)
    private String slug;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(name = "default_hsn_code", length = 16)
    private String defaultHsnCode;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDefaultHsnCode() { return defaultHsnCode; }
    public void setDefaultHsnCode(String defaultHsnCode) { this.defaultHsnCode = defaultHsnCode; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
