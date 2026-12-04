package com.tejasnirman.audit;

import java.time.OffsetDateTime;
import java.util.UUID;

public record AuditEventDto(
        UUID id,
        UUID organizationId,
        UUID actorUserId,
        String actorEmail,
        String action,
        String resourceType,
        String resourceId,
        String ipAddress,
        String traceId,
        OffsetDateTime createdAt,
        String metadataJson
) {
    public static AuditEventDto from(AuditEventEntity e) {
        return new AuditEventDto(
                e.getId(),
                e.getOrganizationId(),
                e.getActorUserId(),
                e.getActorEmail(),
                e.getAction(),
                e.getResourceType(),
                e.getResourceId(),
                e.getIpAddress(),
                e.getTraceId(),
                e.getCreatedAt(),
                e.getMetadataJson()
        );
    }
}
