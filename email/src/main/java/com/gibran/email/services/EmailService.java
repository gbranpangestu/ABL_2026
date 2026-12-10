package com.gibran.email.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger logger =
            LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    @RabbitListener(queues = "emailQueue")
    public void receiveMessage(String message) {

        long startTime = System.nanoTime();

        logger.info("MESSAGE RECEIVED - Data order diterima dari RabbitMQ");

        try {
            SimpleMailMessage email = new SimpleMailMessage();

            email.setTo("gibranpangestu47@gmail.com");
            email.setSubject("Notifikasi Data Order");
            email.setText(
                "Halo,\n\n"
                + "Order Anda telah berhasil diproses.\n\n"
                + "Berikut adalah detail pesanan Anda:\n\n"
                + "================================\n"
                + message
                + "\n================================\n\n"
                + "Terima kasih."
            );

            mailSender.send(email);

            logger.info("EMAIL SENT - Email berhasil dikirim melalui SMTP.");

        } catch (MailException e) {
            logger.error("EMAIL FAILED - Gagal mengirim email melalui SMTP.", e);
            throw e;

        } finally {
            long duration =
                    (System.nanoTime() - startTime) / 1_000_000;

            logger.info(
                    "[MESSAGE] action=email_notification queue=emailQueue duration={}ms",
                    duration
            );
        }
    }
}
