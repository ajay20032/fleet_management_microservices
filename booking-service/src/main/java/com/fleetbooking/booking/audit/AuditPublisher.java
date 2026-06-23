package com.fleetbooking.booking.audit;

import com.fleetbooking.booking.config.RabbitConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuditPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publish(AuditMessage message) {
        rabbitTemplate.convertAndSend(RabbitConfig.AUDIT_EXCHANGE, RabbitConfig.AUDIT_ROUTING_KEY, message);
    }
}
