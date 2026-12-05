
package com.gibran.email.services;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class EmailService {

    private static final Logger logger =
            LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

   @RabbitListener(queues = "emailQueue")
    public void receiveMessage(String message) {

        logger.info("================================");
        logger.info("DATA ORDER DITERIMA");
        logger.info("{}", message);
        logger.info("================================");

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

            logger.info("Email berhasil dikirim ke SMTP.");

        } catch (MailException e) {
            logger.error("Gagal mengirim email: {}", e.getMessage(), e);
            throw e;
        }
    }
}
