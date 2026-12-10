
package com.gibran.order.services;

import java.util.List;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gibran.order.entity.Order;
import com.gibran.order.repository.OrderRepository;
import com.gibran.order.vo.OrderEvent;
import com.gibran.order.vo.Pelanggan;
import com.gibran.order.vo.Produk;

@Service
public class OrderCommandService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private DiscoveryClient discoveryClient;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private ServiceInstance getServiceInstance(String serviceName) {
        List<ServiceInstance> instances =
                discoveryClient.getInstances(serviceName);

        if (instances == null || instances.isEmpty()) {
            throw new IllegalStateException(
                    "Service " + serviceName
                            + " tidak ditemukan di Eureka");
        }

        return instances.get(0);
    }

    private Produk getProduk(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "ID produk harus lebih dari 0");
        }

        ServiceInstance instance = getServiceInstance("PRODUK");

        Produk dataProduk = restTemplate.getForObject(
                instance.getUri() + "/api/produk/" + id,
                Produk.class);

        if (dataProduk == null || dataProduk.getHarga() == null) {
            throw new IllegalStateException(
                    "Data produk tidak ditemukan atau harga tidak tersedia");
        }

        if (dataProduk.getHarga() < 0) {
            throw new IllegalStateException(
                    "Harga produk tidak boleh negatif");
        }

        return dataProduk;
    }

    private Pelanggan getPelanggan(
            Long id, String authorizationHeader) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "ID pelanggan harus lebih dari 0");
        }

        ServiceInstance instance = getServiceInstance("PELANGGAN");

        HttpHeaders headers = new HttpHeaders();

        if (authorizationHeader != null
                && authorizationHeader.startsWith("Bearer ")) {
            headers.set("Authorization", authorizationHeader);
        } else {
            throw new IllegalArgumentException(
                    "Token Authorization tidak tersedia");
        }

        HttpEntity<Void> request = new HttpEntity<>(headers);

        Pelanggan dataPelanggan = restTemplate.exchange(
                instance.getUri() + "/api/pelanggan/" + id,
                HttpMethod.GET,
                request,
                Pelanggan.class
        ).getBody();

        if (dataPelanggan == null) {
            throw new IllegalStateException(
                    "Data pelanggan tidak ditemukan");
        }

        return dataPelanggan;
    }

    // Menambahkan order dan mengirim notifikasi email
    public Order saveOrder(
            Order order, String authorizationHeader) {

        if (order == null) {
            throw new IllegalArgumentException(
                    "Data order tidak boleh kosong");
        }

        if (order.getJumlah() == null || order.getJumlah() <= 0) {
            throw new IllegalArgumentException(
                    "Jumlah order harus lebih dari 0");
        }

        Produk dataProduk = getProduk(order.getProdukId());

        Pelanggan dataPelanggan = getPelanggan(
                order.getPelangganId(), authorizationHeader);

        order.setTotal(
                dataProduk.getHarga() * order.getJumlah());

        Order savedOrder = orderRepository.save(order);

        // Mengirim event CREATE untuk sinkronisasi CQRS
        publishOrderEvent("CREATE", savedOrder);

        // Menyusun isi pesan notifikasi email
        String message =
                "================================\n"
                + "DATA ORDER\n"
                + "================================\n"
                + "Order ID       : " + savedOrder.getId() + "\n"
                + "Produk ID      : " + savedOrder.getProdukId() + "\n"
                + "Pelanggan ID   : " + savedOrder.getPelangganId() + "\n"
                + "Tanggal        : " + savedOrder.getTgl() + "\n"
                + "Jumlah         : " + savedOrder.getJumlah() + "\n"
                + "Total          : Rp " + savedOrder.getTotal() + "\n\n"
                + "================================\n"
                + "DATA PRODUK\n"
                + "================================\n"
                + "ID             : " + dataProduk.getId() + "\n"
                + "Nama Produk    : " + dataProduk.getNama() + "\n"
                + "Harga          : Rp " + dataProduk.getHarga() + "\n"
                + "Deskripsi      : " + dataProduk.getDeskripsi() + "\n\n"
                + "================================\n"
                + "DATA PELANGGAN\n"
                + "================================\n"
                + "ID             : " + dataPelanggan.getId() + "\n"
                + "Nama           : " + dataPelanggan.getNama() + "\n"
                + "Alamat         : " + dataPelanggan.getAlamat() + "\n"
                + "No HP          : " + dataPelanggan.getNoHp() + "\n"
                + "Jenis Kelamin  : "
                + dataPelanggan.getJenisKelamin() + "\n\n"
                + "================================\n"
                + "Terima kasih.";

        // Mengirim notifikasi melalui Fanout Exchange
        rabbitTemplate.convertAndSend(
                "orderExchange",
                "",
                message
        );

        return savedOrder;
    }

    // Mengubah order
    public Order updateOrder(Long id, Order updatedOrder) {

        if (updatedOrder == null) {
            throw new IllegalArgumentException(
                    "Data order tidak boleh kosong");
        }

        Order existingOrder =
                orderRepository.findById(id).orElse(null);

        if (existingOrder == null) {
            return null;
        }

        if (updatedOrder.getJumlah() == null
                || updatedOrder.getJumlah() <= 0) {
            throw new IllegalArgumentException(
                    "Jumlah order harus lebih dari 0");
        }

        Produk dataProduk = getProduk(updatedOrder.getProdukId());

        existingOrder.setProdukId(updatedOrder.getProdukId());

        // ID pelanggan tidak diubah melalui update order.
        existingOrder.setTgl(updatedOrder.getTgl());
        existingOrder.setJumlah(updatedOrder.getJumlah());
        existingOrder.setTotal(
                dataProduk.getHarga() * updatedOrder.getJumlah());

        Order savedOrder = orderRepository.save(existingOrder);

        publishOrderEvent("UPDATE", savedOrder);

        return savedOrder;
    }

    // Menghapus order
    public boolean deleteOrder(Long id) {

        Order order = orderRepository.findById(id).orElse(null);

        if (order == null) {
            return false;
        }

        publishOrderEvent("DELETE", order);

        orderRepository.deleteById(id);

        return true;
    }

    // Sinkronisasi CQRS ke Order Query
    private void publishOrderEvent(String action, Order order) {

        try {
            OrderEvent event = new OrderEvent();

            event.setAction(action);
            event.setId(order.getId());
            event.setProdukId(order.getProdukId());
            event.setPelangganId(order.getPelangganId());
            event.setTgl(order.getTgl());
            event.setJumlah(order.getJumlah());
            event.setTotal(order.getTotal());

            String eventMessage =
                    objectMapper.writeValueAsString(event);

            rabbitTemplate.convertAndSend(
                    "orderQueue",
                    eventMessage
            );

        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                    "Gagal membuat event order", e);
        }
    }
}
