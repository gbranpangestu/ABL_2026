package com.gibran.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;

@SpringBootApplication
public class ConsumerApplication {

    private static final Logger logger =
            LoggerFactory.getLogger(ConsumerApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(ConsumerApplication.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        logger.info("CONSUMER SERVICE BERHASIL DIMULAI DAN SIAP MENERIMA PESAN");
    }

    @EventListener(ContextClosedEvent.class)
    public void onApplicationShutdown() {
        logger.warn("CONSUMER SERVICE SEDANG DIMATIKAN");
    }
}
