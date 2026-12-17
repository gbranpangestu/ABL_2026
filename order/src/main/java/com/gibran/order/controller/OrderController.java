
package com.gibran.order.controller;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import io.jsonwebtoken.Claims;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.gibran.order.entity.Order;
import com.gibran.order.repository.OrderRepository;
import com.gibran.order.services.OrderCommandService;
import com.gibran.order.vo.Pelanggan;
import com.gibran.order.vo.Produk;
//
@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderCommandService orderCommandService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private DiscoveryClient discoveryClient;

    @Autowired
    private RestTemplate restTemplate;

    // Memeriksa apakah pengguna adalah ADMIN
    private boolean isAdmin() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return authentication != null
                && authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));
    }

    // Mengambil ID pelanggan dari JWT
    private Long getPelangganIdFromToken() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !(authentication.getPrincipal() instanceof Claims claims)) {
            throw new AccessDeniedException(
                    "Identitas pengguna tidak valid");
        }

        Object id = claims.get("pelangganId");

        if (!(id instanceof Number)) {
            throw new AccessDeniedException(
                    "Token tidak memiliki ID pelanggan yang valid");
        }

        long pelangganId = ((Number) id).longValue();

        if (pelangganId <= 0) {
            throw new AccessDeniedException(
                    "ID pelanggan tidak valid");
        }

        return pelangganId;
    }

    // Memastikan pengguna hanya mengakses order miliknya,
    // kecuali ADMIN yang dapat mengakses semua order.
    private boolean bolehMengaksesOrder(Order order) {
        if (isAdmin()) {
            return true;
        }

        Long pelangganId = getPelangganIdFromToken();

        return order.getPelangganId() != null
                && order.getPelangganId().equals(pelangganId);
    }

    // Membuat request ke service pelanggan dengan token JWT
    private HttpEntity<Void> buatRequestDenganToken(
            String authorizationHeader) {

        HttpHeaders headers = new HttpHeaders();

        if (authorizationHeader != null
                && authorizationHeader.startsWith("Bearer ")
                && authorizationHeader.length() > 7) {
            headers.set("Authorization", authorizationHeader);
        }

        return new HttpEntity<>(headers);
    }

    // Menampilkan semua order
    @GetMapping
    public ResponseEntity<List<Order>> getAllOrder() {
        List<Order> orders;

        if (isAdmin()) {
            orders = orderRepository.findAll();
        } else {
            Long pelangganId = getPelangganIdFromToken();
            orders = orderRepository.findByPelangganId(pelangganId);
        }

        return ResponseEntity.ok(orders);
    }

    // Menampilkan detail order beserta produk dan pelanggan
    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderById(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false)
                    String authorizationHeader) {

        if (id == null || id <= 0) {
            return ResponseEntity.badRequest()
                    .body(Map.of("pesan", "ID order tidak valid"));
        }

        Order order = orderRepository.findById(id).orElse(null);

        if (order == null) {
            return ResponseEntity.notFound().build();
        }

        if (!bolehMengaksesOrder(order)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "pesan",
                            "Kamu tidak berhak mengakses pesanan ini"));
        }

        List<ServiceInstance> produkInstances =
                discoveryClient.getInstances("PRODUK");

        List<ServiceInstance> pelangganInstances =
                discoveryClient.getInstances("PELANGGAN");

        if (produkInstances == null || produkInstances.isEmpty()
                || pelangganInstances == null
                || pelangganInstances.isEmpty()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of(
                            "pesan",
                            "Service produk atau pelanggan tidak ditemukan di Eureka"));
        }

        try {
            String produkUrl = produkInstances.get(0).getUri()
                    + "/api/produk/" + order.getProdukId();

            String pelangganUrl = pelangganInstances.get(0).getUri()
                    + "/api/pelanggan/" + order.getPelangganId();

            Produk dataProduk = restTemplate.getForObject(
                    produkUrl, Produk.class);

            ResponseEntity<Pelanggan> responsePelanggan =
                    restTemplate.exchange(
                            pelangganUrl,
                            HttpMethod.GET,
                            buatRequestDenganToken(authorizationHeader),
                            Pelanggan.class);

            Pelanggan dataPelanggan = responsePelanggan.getBody();

            Map<String, Object> detailOrder = new LinkedHashMap<>();
            detailOrder.put("id", order.getId());
            detailOrder.put("produkId", order.getProdukId());
            detailOrder.put("pelangganId", order.getPelangganId());
            detailOrder.put("tgl", order.getTgl());
            detailOrder.put("jumlah", order.getJumlah());
            detailOrder.put("total", order.getTotal());

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("order", detailOrder);
            result.put("produk", dataProduk);
            result.put("pelanggan", dataPelanggan);

            return ResponseEntity.ok(
                    Collections.singletonList(result));

        } catch (RestClientException e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of(
                            "pesan",
                            "Gagal mengambil data produk atau pelanggan"));
        }
    }

    // Membuat order
    @PostMapping
    public ResponseEntity<?> createOrder(
            @RequestBody Order order,
            @RequestHeader("Authorization") String authorizationHeader) {

        if (order == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("pesan", "Data order tidak boleh kosong"));
        }

        if (!isAdmin()) {
            Long pelangganId = getPelangganIdFromToken();

            // Pelanggan tidak boleh menentukan ID pelanggan lain dari body.
            order.setPelangganId(pelangganId);
        }

        try {
            Order savedOrder =
                    orderCommandService.saveOrder(order, authorizationHeader);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(savedOrder);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("pesan", e.getMessage()));

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("pesan", e.getMessage()));

        } catch (RestClientException e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of(
                            "pesan",
                            "Gagal mengambil data dari service produk atau pelanggan"));
        }
    }

    // Mengubah order: ADMIN saja
    @PutMapping("/{id}")
    public ResponseEntity<?> updateOrder(
            @PathVariable Long id,
            @RequestBody Order orderBaru) {

        if (!isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "pesan",
                            "Hanya ADMIN yang dapat mengubah pesanan"));
        }

        if (id == null || id <= 0 || orderBaru == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("pesan", "Data order tidak valid"));
        }

        try {
            Order updatedOrder =
                    orderCommandService.updateOrder(id, orderBaru);

            if (updatedOrder == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(updatedOrder);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("pesan", e.getMessage()));

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("pesan", e.getMessage()));

        } catch (RestClientException e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of(
                            "pesan",
                            "Gagal mengambil data produk"));
        }
    }

    // Menghapus order: ADMIN saja
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteOrder(@PathVariable Long id) {

        if (!isAdmin()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of(
                            "pesan",
                            "Hanya ADMIN yang dapat menghapus pesanan"));
        }

        if (id == null || id <= 0) {
            return ResponseEntity.badRequest()
                    .body(Map.of("pesan", "ID order tidak valid"));
        }

        boolean deleted = orderCommandService.deleteOrder(id);

        if (deleted) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }
}
