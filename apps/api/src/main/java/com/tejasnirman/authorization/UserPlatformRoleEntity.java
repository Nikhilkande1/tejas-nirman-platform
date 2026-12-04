package com.tejasnirman.authorization;

import jakarta.persistence.*;

import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "user_platform_roles")
@IdClass(UserPlatformRoleEntity.PlatformRoleId.class)
public class UserPlatformRoleEntity {
    @Id
    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Id
    @Column(name = "role_code", nullable = false, length = 64)
    private String roleCode;

    @Column(name = "granted_at", nullable = false)
    private OffsetDateTime grantedAt;

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }
    public String getRoleCode() { return roleCode; }
    public void setRoleCode(String roleCode) { this.roleCode = roleCode; }
    public OffsetDateTime getGrantedAt() { return grantedAt; }
    public void setGrantedAt(OffsetDateTime grantedAt) { this.grantedAt = grantedAt; }

    public static class PlatformRoleId implements Serializable {
        private UUID userId;
        private String roleCode;

        public PlatformRoleId() {}
        public PlatformRoleId(UUID userId, String roleCode) {
            this.userId = userId;
            this.roleCode = roleCode;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof PlatformRoleId that)) return false;
            return Objects.equals(userId, that.userId) && Objects.equals(roleCode, that.roleCode);
        }

        @Override
        public int hashCode() {
            return Objects.hash(userId, roleCode);
        }
    }
}
