package com.fleetbooking.audit.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "audit_log")
@Getter
@Setter
@NoArgsConstructor
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "entity_type", nullable = false, length = 40)
    private String entityType;

    @Column(name = "entity_id", nullable = false)
    private Long entityId;

    @Column(name = "action", nullable = false, length = 40)
    private String action;

    @Column(name = "actor", nullable = false, length = 60)
    private String actor;

    @Column(name = "before_state", length = 200)
    private String beforeState;

    @Column(name = "after_state", length = 200)
    private String afterState;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt = Instant.now();

    public AuditLog(String entityType, Long entityId, String action, String actor, String beforeState, String afterState, Instant occurredAt) {
        this.entityType = entityType;
        this.entityId = entityId;
        this.action = action;
        this.actor = actor;
        this.beforeState = beforeState;
        this.afterState = afterState;
        this.occurredAt = occurredAt;
    }
}
