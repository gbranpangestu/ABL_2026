
package com.gibran.order_query;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean
    public Queue orderQueue() {
        return new Queue("orderQueue", true);
    }

    @Bean
    public Queue produkQueue() {
        return new Queue("produkQueue", true);
    }

    @Bean
    public Queue pelangganQueue() {
        return new Queue("pelangganQueue", true);
    }
}
