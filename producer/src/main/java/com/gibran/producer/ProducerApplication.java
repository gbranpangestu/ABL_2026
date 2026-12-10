package com.gibran.producer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;

@SpringBootApplication
public class ProducerApplication {

    private static final Logger logger =
            LoggerFactory.getLogger(ProducerApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(ProducerApplication.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        logger.info("PRODUCER SERVICE BERHASIL DIMULAI DAN SIAP MENERIMA REQUEST");
    }

    @EventListener(ContextClosedEvent.class)
    public void onApplicationShutdown() {
        logger.warn("PRODUCER SERVICE SEDANG DIMATIKAN");
    }
}
