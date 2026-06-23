package com.fleetbooking.audit.dto;

import java.time.Instant;

// Mirrors booking-service's AuditMessage - this is the wire contract both
// sides agree on. A schema registry (Avro/Protobuf) is the natural next
// step once more services start publishing audit events.
public record AuditMessage(
        String entityType,
        Long entityId,
        String action,
        String actor,
        String beforeState,
        String afterState,
        Instant occurredAt
) {}
