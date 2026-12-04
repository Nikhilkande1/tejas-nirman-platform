package com.tejasnirman.identity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "user_profiles")
public class UserProfileEntity {
    @Id
    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "preferred_locale", nullable = false, length = 16)
    private String preferredLocale;

    @Column(name = "preferred_unit_system", nullable = false, length = 24)
    private String preferredUnitSystem;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public String getPreferredLocale() { return preferredLocale; }
    public void setPreferredLocale(String preferredLocale) { this.preferredLocale = preferredLocale; }
    public String getPreferredUnitSystem() { return preferredUnitSystem; }
    public void setPreferredUnitSystem(String preferredUnitSystem) { this.preferredUnitSystem = preferredUnitSystem; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
