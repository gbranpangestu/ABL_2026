
package com.gibran.produk;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean
    public Queue produkQueue() {
        return new Queue("produkQueue", true);
    }
}
