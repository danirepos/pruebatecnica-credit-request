package com.danirepos.creditrequest.infrastructure.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    @Bean
    TopicExchange creditEventsExchange(@Value("${credit.events.exchange}") String exchangeName) {
        return new TopicExchange(exchangeName, true, false);
    }

    @Bean
    Queue creditRequestRegisteredQueue() {
        return QueueBuilder.durable("credit.request.registered.queue").build();
    }

    @Bean
    Queue creditRequestStatusUpdatedQueue() {
        return QueueBuilder.durable("credit.request.status_changed.queue").build();
    }

    @Bean
    Binding creditRequestRegisteredBinding(
            Queue creditRequestRegisteredQueue,
            TopicExchange creditEventsExchange,
            @Value("${credit.events.registered-routing-key}") String routingKey
    ) {
        return BindingBuilder.bind(creditRequestRegisteredQueue).to(creditEventsExchange).with(routingKey);
    }

    @Bean
    Binding creditRequestStatusUpdatedBinding(
            Queue creditRequestStatusUpdatedQueue,
            TopicExchange creditEventsExchange,
            @Value("${credit.events.status-changed-routing-key}") String routingKey
    ) {
        return BindingBuilder.bind(creditRequestStatusUpdatedQueue).to(creditEventsExchange).with(routingKey);
    }

    @Bean
    Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
