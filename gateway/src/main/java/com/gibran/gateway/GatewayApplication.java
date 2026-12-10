
package com.gibran.gateway;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;

@SpringBootApplication
public class GatewayApplication {

    private static final Logger logger =
            LoggerFactory.getLogger(GatewayApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        logger.info("GATEWAY SERVICE BERHASIL DIMULAI DAN SIAP MENERIMA REQUEST");
    }

    @EventListener(ContextClosedEvent.class)
    public void onApplicationShutdown() {
        logger.warn("GATEWAY SERVICE SEDANG DIMATIKAN");
    }
}
