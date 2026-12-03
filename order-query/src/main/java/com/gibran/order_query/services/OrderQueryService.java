
package com.gibran.order_query.services;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.gibran.order_query.entity.Order;
import com.gibran.order_query.repository.OrderRepository;

@Service
public class OrderQueryService {

    private final OrderRepository orderRepository;

    public OrderQueryService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public List<Order> getAllOrder() {
        return orderRepository.findAll();
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id).orElse(null);
    }

    public List<Order> getOrderByPelangganId(Long pelangganId) {
        return orderRepository.findByPelangganId(pelangganId);
    }
}
