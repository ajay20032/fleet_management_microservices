package com.fleetbooking.audit.listener;

import com.fleetbooking.audit.config.RabbitConfig;
import com.fleetbooking.audit.dto.AuditMessage;
import com.fleetbooking.audit.entity.AuditLog;
import com.fleetbooking.audit.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuditMessageListener {

    private final AuditLogRepository auditLogRepository;

    @RabbitListener(queues = RabbitConfig.AUDIT_QUEUE)
    public void onAuditMessage(AuditMessage message) {
        AuditLog log = new AuditLog(
                message.entityType(),
                message.entityId(),
                message.action(),
                message.actor(),
                message.beforeState(),
                message.afterState(),
                message.occurredAt()
        );
        auditLogRepository.save(log);
    }
}
