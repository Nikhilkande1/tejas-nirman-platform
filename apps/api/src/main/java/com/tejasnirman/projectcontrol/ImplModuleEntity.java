package com.tejasnirman.projectcontrol;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "implementation_modules")
public class ImplModuleEntity {
    @Id
    private UUID id;

    @Column(name = "implementation_project_id", nullable = false)
    private UUID implementationProjectId;

    @Column(nullable = false, length = 48)
    private String code;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 300)
    private String description;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getImplementationProjectId() { return implementationProjectId; }
    public void setImplementationProjectId(UUID implementationProjectId) { this.implementationProjectId = implementationProjectId; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
}
