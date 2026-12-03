
package com.gibran.order_query;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gibran.order_query.entity.Order;
import com.gibran.order_query.repository.OrderRepository;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OrderEventListener {

    private final OrderRepository orderRepository;
    private final ObjectMapper objectMapper;

    public OrderEventListener(
            OrderRepository orderRepository,
            ObjectMapper objectMapper) {
        this.orderRepository = orderRepository;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(queues = "orderQueue")
    @Transactional
    public void receiveOrderEvent(String message) {
        try {
            OrderMessage event =
                    objectMapper.readValue(message, OrderMessage.class);

            if (event.getId() == null || event.getId() <= 0) {
                throw new IllegalArgumentException(
                        "ID order tidak valid");
            }

            String action = event.getAction();

            if (action == null || action.isBlank()) {
                throw new IllegalArgumentException(
                        "Action event tidak boleh kosong");
            }

            if ("DELETE".equalsIgnoreCase(action)) {
                orderRepository.deleteById(event.getId());

                System.out.println(
                        "Order dihapus dari database Query: "
                                + event.getId());
                return;
            }

            if (!"CREATE".equalsIgnoreCase(action)
                    && !"UPDATE".equalsIgnoreCase(action)) {
                throw new IllegalArgumentException(
                        "Action event tidak dikenal: " + action);
            }

            if (event.getProdukId() == null
                    || event.getPelangganId() == null
                    || event.getTgl() == null
                    || event.getJumlah() == null
                    || event.getJumlah() <= 0
                    || event.getTotal() == null) {
                throw new IllegalArgumentException(
                        "Data event order tidak lengkap");
            }

            Order order = orderRepository.findById(event.getId())
                    .orElseGet(() -> {
                        Order newOrder = new Order();
                        newOrder.setId(event.getId());
                        return newOrder;
                    });

            order.setProdukId(event.getProdukId());
            order.setPelangganId(event.getPelangganId());
            order.setTgl(event.getTgl());
            order.setJumlah(event.getJumlah());
            order.setTotal(event.getTotal());

            orderRepository.save(order);

            System.out.println(
                    "Order berhasil disinkronkan: "
                            + event.getId() + " - " + action);

        } catch (Exception e) {
            System.err.println(
                    "Gagal memproses event order: " + e.getMessage());

            throw new IllegalStateException(
                    "Pemrosesan event order gagal", e);
        }
    }
}
