
package com.gibran.order_query.controller;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.gibran.order_query.entity.Order;
import com.gibran.order_query.services.OrderQueryService;
import com.gibran.order_query.vo.PelangganResponse;
import com.gibran.order_query.vo.ProdukResponse;
//
@RestController
@RequestMapping("/api/order")
public class OrderQueryController {

    @Autowired
    private OrderQueryService orderQueryService;

    @Autowired
    private DiscoveryClient discoveryClient;

    @Autowired
    private RestTemplate restTemplate;

    // Membuat request dengan token jika tersedia.
    // Order Query sendiri tidak memvalidasi JWT.
    private HttpEntity<Void> buatRequestDenganToken(
            String authorizationHeader) {

        HttpHeaders headers = new HttpHeaders();

        if (authorizationHeader != null
                && authorizationHeader.startsWith("Bearer ")
                && authorizationHeader.length() > 7) {

            headers.set(
                    "Authorization",
                    authorizationHeader);
        }

        return new HttpEntity<>(headers);
    }

    // Menampilkan semua order
    @GetMapping
    public ResponseEntity<List<Order>> getAllOrder() {

        List<Order> orders =
                orderQueryService.getAllOrder();

        return ResponseEntity.ok(orders);
    }

    // Menampilkan detail order beserta produk dan pelanggan
    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderById(
            @PathVariable Long id,
            @RequestHeader(
                    value = "Authorization",
                    required = false)
                    String authorizationHeader) {

        if (id == null || id <= 0) {
            return ResponseEntity.badRequest()
                    .body(Map.of(
                            "pesan",
                            "ID order tidak valid"));
        }

        Order order =
                orderQueryService.getOrderById(id);

        if (order == null) {
            return ResponseEntity.notFound().build();
        }

        List<ServiceInstance> produkInstances =
                discoveryClient.getInstances("PRODUK");

        if (produkInstances == null
                || produkInstances.isEmpty()) {

            return ResponseEntity
                    .status(503)
                    .body(Map.of(
                            "pesan",
                            "Service produk tidak ditemukan di Eureka"));
        }

        try {
            String produkUrl =
                    produkInstances.get(0).getUri()
                    + "/api/produk/"
                    + order.getProdukId();

            ProdukResponse dataProduk =
                    restTemplate.getForObject(
                            produkUrl,
                            ProdukResponse.class);

            // Data pelanggan hanya diambil jika token tersedia.
            PelangganResponse dataPelanggan = null;

            if (authorizationHeader != null
                    && authorizationHeader.startsWith("Bearer ")
                    && authorizationHeader.length() > 7) {

                List<ServiceInstance> pelangganInstances =
                        discoveryClient.getInstances("PELANGGAN");

                if (pelangganInstances == null
                        || pelangganInstances.isEmpty()) {

                    return ResponseEntity
                            .status(503)
                            .body(Map.of(
                                    "pesan",
                                    "Service pelanggan tidak ditemukan di Eureka"));
                }

                String pelangganUrl =
                        pelangganInstances.get(0).getUri()
                        + "/api/pelanggan/"
                        + order.getPelangganId();

                ResponseEntity<PelangganResponse> response =
                        restTemplate.exchange(
                                pelangganUrl,
                                HttpMethod.GET,
                                buatRequestDenganToken(
                                        authorizationHeader),
                                PelangganResponse.class);

                dataPelanggan = response.getBody();
            }

            Map<String, Object> detailOrder =
                    new LinkedHashMap<>();

            detailOrder.put("id", order.getId());
            detailOrder.put("produkId", order.getProdukId());
            detailOrder.put("pelangganId", order.getPelangganId());
            detailOrder.put("tgl", order.getTgl());
            detailOrder.put("jumlah", order.getJumlah());
            detailOrder.put("total", order.getTotal());

            Map<String, Object> result =
                    new LinkedHashMap<>();

            result.put("order", detailOrder);
            result.put("produk", dataProduk);
            result.put("pelanggan", dataPelanggan);

            return ResponseEntity.ok(
                    Collections.singletonList(result));

        } catch (RestClientException e) {

            return ResponseEntity
                    .status(502)
                    .body(Map.of(
                            "pesan",
                            "Gagal mengambil data dari service produk atau pelanggan"));
        }
    }
}
