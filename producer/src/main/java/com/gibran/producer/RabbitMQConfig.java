
package com.gibran.producer;

import org.springframework.amqp.core.FanoutExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean
    public FanoutExchange orderExchange() {
        return new FanoutExchange("orderExchange", true, false);
    }
}
