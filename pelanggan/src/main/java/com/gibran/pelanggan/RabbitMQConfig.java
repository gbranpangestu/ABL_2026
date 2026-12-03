
package com.gibran.pelanggan;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean
    public Queue pelangganQueue() {
        return new Queue("pelangganQueue", true);
    }
}
