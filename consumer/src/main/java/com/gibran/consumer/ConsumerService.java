package com.gibran.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class ConsumerService {

    private static final Logger logger =
            LoggerFactory.getLogger(ConsumerService.class);

    @RabbitListener(queues = "consumerQueue")
    public void receiveMessage(String message) {
        long startTime = System.nanoTime();

        try {
            logger.info("MESSAGE RECEIVED - Consumer menerima pesan dari RabbitMQ");

            // Proses pesan
            logger.info("MESSAGE PROCESSED - Pesan berhasil diproses");

        } catch (Exception e) {
            logger.error("MESSAGE PROCESSING FAILED - Gagal memproses pesan", e);
            throw e;
        } finally {
            long duration =
                    (System.nanoTime() - startTime) / 1_000_000;

            logger.info(
                    "[MESSAGE] action=consume queue=consumerQueue duration={}ms",
                    duration
            );
        }
    }
}
