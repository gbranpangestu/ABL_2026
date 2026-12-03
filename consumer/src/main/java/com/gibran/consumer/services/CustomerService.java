package com.gibran.consumer.services;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service 
public class CustomerService{
    @RabbitListener (queues = "myQueue")
    public void receiveMessage(String message){
        System.out.println("Received:" + message);
    }
}
