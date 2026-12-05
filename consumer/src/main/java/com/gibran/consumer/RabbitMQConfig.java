
package com.gibran.consumer;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean
    public Queue consumerQueue() {
        return new Queue("consumerQueue", true);
    }

    @Bean
    public FanoutExchange orderExchange() {
        return new FanoutExchange("orderExchange", true, false);
    }

    @Bean
    public Binding consumerBinding(
            Queue consumerQueue,
            FanoutExchange orderExchange) {
        return BindingBuilder
                .bind(consumerQueue)
                .to(orderExchange);
    }
}
