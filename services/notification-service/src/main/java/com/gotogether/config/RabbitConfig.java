package com.gotogether.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String REQUEST_EXCHANGE = "request.events";
    public static final String TRIP_EXCHANGE = "trip.events";

    @Bean
    public Queue requestCreatedQueue() {
        return QueueBuilder.durable("notification.request.created")
                .withArgument("x-dead-letter-exchange", "dlx.exchange")
                .withArgument("x-dead-letter-routing-key", "dlq")
                .build();
    }

    @Bean
    public Queue requestApprovedQueue() {
        return QueueBuilder.durable("notification.request.approved")
                .withArgument("x-dead-letter-exchange", "dlx.exchange")
                .withArgument("x-dead-letter-routing-key", "dlq")
                .build();
    }

    @Bean
    public Queue requestRejectedQueue() {
        return QueueBuilder.durable("notification.request.rejected")
                .withArgument("x-dead-letter-exchange", "dlx.exchange")
                .withArgument("x-dead-letter-routing-key", "dlq")
                .build();
    }

    @Bean
    public Queue tripCancelledQueue() {
        return QueueBuilder.durable("notification.trip.cancelled")
                .withArgument("x-dead-letter-exchange", "dlx.exchange")
                .withArgument("x-dead-letter-routing-key", "dlq")
                .build();
    }

    @Bean
    public DirectExchange requestExchange() {
        return new DirectExchange(REQUEST_EXCHANGE, true, false);
    }

    @Bean
    public DirectExchange tripExchange() {
        return new DirectExchange(TRIP_EXCHANGE, true, false);
    }

    @Bean
    public Binding requestCreatedBinding() {
        return BindingBuilder.bind(requestCreatedQueue())
                .to(requestExchange()).with("request.created");
    }

    @Bean
    public Binding requestApprovedBinding() {
        return BindingBuilder.bind(requestApprovedQueue())
                .to(requestExchange()).with("request.approved");
    }

    @Bean
    public Binding requestRejectedBinding() {
        return BindingBuilder.bind(requestRejectedQueue())
                .to(requestExchange()).with("request.rejected");
    }

    @Bean
    public Binding tripCancelledBinding() {
        return BindingBuilder.bind(tripCancelledQueue())
                .to(tripExchange()).with("trip.cancelled");
    }

    @Bean
    public DirectExchange dlxExchange() {
        return new DirectExchange("dlx.exchange");
    }

    @Bean
    public Queue dlq() {
        return QueueBuilder.durable("notification.dlq").build();
    }

    @Bean
    public Binding dlqBinding() {
        return BindingBuilder.bind(dlq()).to(dlxExchange()).with("dlq");
    }
}