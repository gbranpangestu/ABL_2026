
package com.gibran.email;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean
    public Queue emailQueue() {
        return new Queue("emailQueue", true);
    }

    @Bean
    public FanoutExchange orderExchange() {
        return new FanoutExchange("orderExchange", true, false);
    }

    @Bean
    public Binding emailBinding(
            Queue emailQueue,
            FanoutExchange orderExchange) {
        return BindingBuilder
                .bind(emailQueue)
                .to(orderExchange);
    }
}
