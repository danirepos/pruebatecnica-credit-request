package com.danirepos.creditrequest.infrastructure.adapter.out.messaging;

import com.danirepos.creditrequest.domain.model.CreditRequest;
import com.danirepos.creditrequest.domain.model.RequestStatus;
import com.danirepos.creditrequest.domain.port.out.CreditRequestEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.Map;

@Component
public class RabbitCreditRequestEventPublisher implements CreditRequestEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(RabbitCreditRequestEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String registeredRoutingKey;
    private final String statusChangedRoutingKey;

    public RabbitCreditRequestEventPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${credit.events.exchange}") String exchange,
            @Value("${credit.events.registered-routing-key}") String registeredRoutingKey,
            @Value("${credit.events.status-changed-routing-key}") String statusChangedRoutingKey
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.registeredRoutingKey = registeredRoutingKey;
        this.statusChangedRoutingKey = statusChangedRoutingKey;
    }

    @Override
    public void publishRequestRegistered(CreditRequest creditRequest) {
        publish(registeredRoutingKey, Map.of(
                "eventType", "credit.request.registered",
                "requestId", creditRequest.id().toString(),
                "status", creditRequest.status().name(),
                "occurredAt", OffsetDateTime.now().toString()
        ));
    }

    @Override
    public void publishStatusUpdated(CreditRequest creditRequest, RequestStatus oldStatus) {
        publish(statusChangedRoutingKey, Map.of(
                "eventType", "credit.request.status_changed",
                "requestId", creditRequest.id().toString(),
                "oldStatus", oldStatus.name(),
                "newStatus", creditRequest.status().name(),
                "occurredAt", OffsetDateTime.now().toString()
        ));
    }

    private void publish(String routingKey, Map<String, String> payload) {
        try {
            rabbitTemplate.convertAndSend(exchange, routingKey, payload);
        } catch (AmqpException ex) {
            log.warn("Could not publish RabbitMQ event with routing key {}", routingKey, ex);
        }
    }
}
