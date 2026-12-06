package com.tejasnirman.organization;

import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "organizations")
public class OrganizationEntity {
    @Id
    private UUID id;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(nullable = false, unique = true, length = 160)
    private String slug;

    @Column(name = "org_type", nullable = false, length = 40)
    private String orgType;

    @Column(length = 20)
    private String gstin;

    @Column(length = 16)
    private String pan;

    @Column(length = 30)
    private String cin;

    @Column(nullable = false, length = 32)
    private String status;

    @Column(name = "primary_city_id", nullable = false)
    private UUID primaryCityId;

    @Version
    @Column(nullable = false)
    private long version;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getOrgType() { return orgType; }
    public void setOrgType(String orgType) { this.orgType = orgType; }
    public String getGstin() { return gstin; }
    public void setGstin(String gstin) { this.gstin = gstin; }
    public String getPan() { return pan; }
    public void setPan(String pan) { this.pan = pan; }
    public String getCin() { return cin; }
    public void setCin(String cin) { this.cin = cin; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public UUID getPrimaryCityId() { return primaryCityId; }
    public void setPrimaryCityId(UUID primaryCityId) { this.primaryCityId = primaryCityId; }
    public long getVersion() { return version; }
    public void setVersion(long version) { this.version = version; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
