package com.fleetbooking.audit.controller;

import com.fleetbooking.audit.entity.AuditLog;
import com.fleetbooking.audit.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
public class AuditController {

    private final AuditLogRepository auditLogRepository;

    // e.g. GET /api/audit?entityType=Booking&entityId=1
    @GetMapping
    public List<AuditLog> findFor(@RequestParam String entityType, @RequestParam Long entityId) {
        return auditLogRepository.findByEntityTypeAndEntityIdOrderByOccurredAtDesc(entityType, entityId);
    }
}
