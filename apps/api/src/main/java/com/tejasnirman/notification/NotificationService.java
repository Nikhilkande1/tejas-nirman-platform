package com.tejasnirman.notification;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tejasnirman.shared.DomainException;
import com.tejasnirman.shared.ErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    public NotificationService(
            NotificationRepository notificationRepository,
            OutboxEventRepository outboxEventRepository,
            ObjectMapper objectMapper
    ) {
        this.notificationRepository = notificationRepository;
        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void enqueueOutboxEvent(String aggregateType, UUID aggregateId, String eventType, Map<String, Object> payload) {
        OffsetDateTime now = OffsetDateTime.now();
        OutboxEventEntity evt = new OutboxEventEntity();
        evt.setId(UUID.randomUUID());
        evt.setAggregateType(aggregateType);
        evt.setAggregateId(aggregateId);
        evt.setEventType(eventType);
        try {
            evt.setPayloadJson(objectMapper.writeValueAsString(payload != null ? payload : Map.of()));
        } catch (Exception ignored) {
            evt.setPayloadJson("{}");
        }
        evt.setStatus("PENDING");
        evt.setRetryCount(0);
        evt.setNextAttemptAt(now);
        evt.setCreatedAt(now);
        outboxEventRepository.save(evt);
    }

    @Transactional
    public void notifyInApp(UUID userId, UUID organizationId, String title, String body, String linkUrl) {
        NotificationEntity n = new NotificationEntity();
        n.setId(UUID.randomUUID());
        n.setUserId(userId);
        n.setOrganizationId(organizationId);
        n.setChannel("IN_APP");
        n.setTitle(title);
        n.setBody(body);
        n.setLinkUrl(linkUrl);
        n.setCreatedAt(OffsetDateTime.now());
        notificationRepository.save(n);
    }

    @Transactional(readOnly = true)
    public List<NotificationDto> listMine(UUID userId) {
        return notificationRepository.findTop30ByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(NotificationDto::from)
                .toList();
    }

    @Transactional
    public void markRead(UUID userId, UUID notificationId) {
        NotificationEntity n = notificationRepository.findByIdAndUserId(notificationId, userId)
                .orElseThrow(() -> new DomainException(ErrorCode.RESOURCE_NOT_FOUND, "Notification not found"));
        if (n.getReadAt() == null) {
            n.setReadAt(OffsetDateTime.now());
            notificationRepository.save(n);
        }
    }

    public record NotificationDto(
            UUID id,
            UUID organizationId,
            String title,
            String body,
            String linkUrl,
            OffsetDateTime readAt,
            OffsetDateTime createdAt
    ) {
        public static NotificationDto from(NotificationEntity n) {
            return new NotificationDto(
                    n.getId(),
                    n.getOrganizationId(),
                    n.getTitle(),
                    n.getBody(),
                    n.getLinkUrl(),
                    n.getReadAt(),
                    n.getCreatedAt()
            );
        }
    }
}
