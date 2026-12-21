package com.logistiq.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    public static final String EXCHANGE = "logistiq.events";
    public static final String SHIPMENT_EVENTS_QUEUE = "logistiq.shipment.events";
    public static final String NOTIFICATION_QUEUE = "logistiq.notifications";
    public static final String TRACKING_QUEUE = "logistiq.tracking.updates";

    @Bean
    public TopicExchange logistiqExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue shipmentEventsQueue() {
        return new Queue(SHIPMENT_EVENTS_QUEUE, true);
    }

    @Bean
    public Queue notificationQueue() {
        return new Queue(NOTIFICATION_QUEUE, true);
    }

    @Bean
    public Queue trackingQueue() {
        return new Queue(TRACKING_QUEUE, true);
    }

    @Bean
    public Binding shipmentBinding(Queue shipmentEventsQueue, TopicExchange logistiqExchange) {
        return BindingBuilder.bind(shipmentEventsQueue).to(logistiqExchange).with("shipment.#");
    }

    @Bean
    public Binding notificationBinding(Queue notificationQueue, TopicExchange logistiqExchange) {
        return BindingBuilder.bind(notificationQueue).to(logistiqExchange).with("notification.#");
    }

    @Bean
    public Binding trackingBinding(Queue trackingQueue, TopicExchange logistiqExchange) {
        return BindingBuilder.bind(trackingQueue).to(logistiqExchange).with("tracking.#");
    }

    @Bean
    public Jackson2JsonMessageConverter jacksonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
