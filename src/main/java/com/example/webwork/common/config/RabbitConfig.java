package com.example.webwork.common.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "work.order.exchange";
    public static final String QUEUE = "work.order.notify.queue";
    public static final String ROUTING_KEY = "order.created";

    @Bean
    public DirectExchange orderExchange() {
        return new DirectExchange(EXCHANGE);
    }

    @Bean
    public Queue orderNotifyQueue() {
        return new Queue(QUEUE, true);
    }

    @Bean
    public Binding orderBinding(Queue orderNotifyQueue, DirectExchange orderExchange) {
        return BindingBuilder.bind(orderNotifyQueue).to(orderExchange).with(ROUTING_KEY);
    }
}
