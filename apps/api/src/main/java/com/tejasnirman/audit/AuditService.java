package com.tejasnirman.audit;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.MDC;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class AuditService {
    private final AuditEventRepository auditEventRepository;
    private final ObjectMapper objectMapper;

    public AuditService(AuditEventRepository auditEventRepository, ObjectMapper objectMapper) {
        this.auditEventRepository = auditEventRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void record(
            UUID organizationId,
            UUID actorUserId,
            String actorEmail,
            String action,
            String resourceType,
            String resourceId,
            String ipAddress,
            Map<String, Object> metadata
    ) {
        AuditEventEntity event = new AuditEventEntity();
        event.setId(UUID.randomUUID());
        event.setOrganizationId(organizationId);
        event.setActorUserId(actorUserId);
        event.setActorEmail(actorEmail);
        event.setAction(action);
        event.setResourceType(resourceType);
        event.setResourceId(resourceId);
        event.setIpAddress(ipAddress);
        event.setTraceId(MDC.get("traceId"));
        event.setCreatedAt(OffsetDateTime.now());
        if (metadata != null && !metadata.isEmpty()) {
            try {
                event.setMetadataJson(objectMapper.writeValueAsString(metadata));
            } catch (JsonProcessingException ignored) {
                event.setMetadataJson(null);
            }
        }
        auditEventRepository.save(event);
    }

    @Transactional(readOnly = true)
    public Page<AuditEventDto> listByOrganization(UUID organizationId, Pageable pageable) {
        return auditEventRepository.findByOrganizationIdOrderByCreatedAtDesc(organizationId, pageable)
                .map(AuditEventDto::from);
    }

    @Transactional(readOnly = true)
    public List<AuditEventDto> recentByOrganization(UUID organizationId) {
        return auditEventRepository.findTop10ByOrganizationIdOrderByCreatedAtDesc(organizationId)
                .stream()
                .map(AuditEventDto::from)
                .toList();
    }
}
