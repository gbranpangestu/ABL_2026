package com.gibran.produk;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;

@SpringBootApplication
public class ProdukApplication {

    private static final Logger logger =
            LoggerFactory.getLogger(ProdukApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(ProdukApplication.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        logger.info("PRODUK SERVICE BERHASIL DIMULAI DAN SIAP MENERIMA REQUEST");
    }

    @EventListener(ContextClosedEvent.class)
    public void onApplicationShutdown() {
        logger.warn("PRODUK SERVICE SEDANG DIMATIKAN");
    }
}
