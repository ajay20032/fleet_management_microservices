package com.fleetbooking.booking.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String AUDIT_EXCHANGE = "fleet.audit.exchange";
    public static final String AUDIT_ROUTING_KEY = "audit.events";

    // Declared here too (idempotent) so booking-service can publish even if
    // audit-service hasn't started yet on a fresh broker.
    @Bean
    public TopicExchange auditExchange() {
        return new TopicExchange(AUDIT_EXCHANGE);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
