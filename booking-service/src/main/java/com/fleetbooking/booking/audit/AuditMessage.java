package com.fleetbooking.booking.audit;

import java.io.Serializable;
import java.time.Instant;

/**
 * Published to RabbitMQ instead of Spring's in-process ApplicationEvent.
 * audit-service owns a matching copy of this shape and persists it.
 */
public record AuditMessage(
        String entityType,
        Long entityId,
        String action,
        String actor,
        String beforeState,
        String afterState,
        Instant occurredAt
) implements Serializable {
    public static AuditMessage of(String entityType, Long entityId, String action, String actor, String before, String after) {
        return new AuditMessage(entityType, entityId, action, actor, before, after, Instant.now());
    }
}
