
package com.gibran.email.services;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @RabbitListener(queues = "myQueue")
    public void receiveMessage(String message) {

        System.out.println("================================");
        System.out.println("DATA ORDER DITERIMA");
        System.out.println(message);
        System.out.println("================================");

        try {
            SimpleMailMessage email = new SimpleMailMessage();

            email.setTo("zahrahanena17@gmail.com");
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

            System.out.println("Email berhasil dikirim ke SMTP.");

        } catch (MailException e) {
            System.err.println(
                "Gagal mengirim email: " + e.getMessage()
            );
            throw e;
        }
    }
}
