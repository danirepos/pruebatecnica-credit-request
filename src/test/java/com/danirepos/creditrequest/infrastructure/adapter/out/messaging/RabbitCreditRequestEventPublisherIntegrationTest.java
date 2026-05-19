package com.danirepos.creditrequest.infrastructure.adapter.out.messaging;

import com.danirepos.creditrequest.domain.model.CreditRequest;
import com.danirepos.creditrequest.domain.model.RequestStatus;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
class RabbitCreditRequestEventPublisherIntegrationTest {

    @Container
    static RabbitMQContainer rabbit = new RabbitMQContainer(DockerImageName.parse("rabbitmq:3.13-management-alpine"))
            .withAdminUser("credit")
            .withAdminPassword("credit");

    @Test
    void publishesRegisteredEventToRabbitMq() {
        CachingConnectionFactory connectionFactory = new CachingConnectionFactory(
                rabbit.getHost(),
                rabbit.getAmqpPort()
        );
        try {
            connectionFactory.setUsername("credit");
            connectionFactory.setPassword("credit");

            RabbitAdmin admin = new RabbitAdmin(connectionFactory);
            TopicExchange exchange = new TopicExchange("credit.events");
            Queue queue = new Queue("credit.request.registered.queue", true);
            admin.declareExchange(exchange);
            admin.declareQueue(queue);
            admin.declareBinding(BindingBuilder.bind(queue).to(exchange).with("credit.request.registered"));

            RabbitTemplate template = new RabbitTemplate(connectionFactory);
            template.setMessageConverter(new Jackson2JsonMessageConverter());
            RabbitCreditRequestEventPublisher publisher = new RabbitCreditRequestEventPublisher(
                    template,
                    "credit.events",
                    "credit.request.registered",
                    "credit.request.status_changed"
            );

            CreditRequest creditRequest = sampleRequest();
            publisher.publishRequestRegistered(creditRequest);

            Object message = template.receiveAndConvert("credit.request.registered.queue", 5000);
            assertThat(message).isNotNull();
            assertThat(message.toString()).contains(creditRequest.id().toString());
        } finally {
            connectionFactory.destroy();
        }
    }

    private CreditRequest sampleRequest() {
        OffsetDateTime now = OffsetDateTime.parse("2026-05-16T12:00:00Z");
        return CreditRequest.restore(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Juan Perez Ramirez",
                "juan.perez@example.com",
                "PERJ850101ABC",
                new BigDecimal("250000.00"),
                "MXN",
                24,
                new BigDecimal("0.18"),
                new BigDecimal("12481.06"),
                new BigDecimal("299545.44"),
                new BigDecimal("14500.00"),
                new BigDecimal("13000.00"),
                java.time.LocalDate.parse("2026-05-15"),
                RequestStatus.CREATED,
                null,
                now,
                now
        );
    }
}
