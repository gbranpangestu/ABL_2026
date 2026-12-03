
package com.gibran.produk.services;

import java.util.List;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gibran.produk.entity.produk;
import com.gibran.produk.repository.produkRepository;
import com.gibran.produk.vo.ProdukEvent;

@Service
public class produkServices {

    @Autowired
    private produkRepository produkRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    // Menampilkan semua produk
    public List<produk> getAllProduk() {
        return produkRepository.findAll();
    }

    // Menambahkan produk dan mengirim event CREATE
    public produk saveProduk(produk produk) {
        produk savedProduk = produkRepository.save(produk);

        publishProdukEvent("CREATE", savedProduk);

        return savedProduk;
    }

    // Mencari produk berdasarkan ID
    public produk getProdukById(Long id) {
        return produkRepository.findById(id).orElse(null);
    }

    // Menghapus produk dan mengirim event DELETE
    public void deleteProduk(Long id) {
        produk existingProduk =
                produkRepository.findById(id).orElse(null);

        if (existingProduk != null) {
            publishProdukEvent("DELETE", existingProduk);
            produkRepository.deleteById(id);
        }
    }

    // Mengubah produk dan mengirim event UPDATE
    public produk updateProduk(Long id, produk updatedProduk) {
        produk existingProduk =
                produkRepository.findById(id).orElse(null);

        if (existingProduk == null) {
            return null;
        }

        existingProduk.setNama(updatedProduk.getNama());
        existingProduk.setHarga(updatedProduk.getHarga());
        existingProduk.setDeskripsi(updatedProduk.getDeskripsi());
        existingProduk.setJenisProduk(updatedProduk.getJenisProduk());

        produk savedProduk = produkRepository.save(existingProduk);

        publishProdukEvent("UPDATE", savedProduk);

        return savedProduk;
    }

    // Mengirim event produk ke RabbitMQ
    private void publishProdukEvent(String action, produk dataProduk) {
        try {
            ProdukEvent event = new ProdukEvent();

            event.setAction(action);
            event.setId(dataProduk.getId());
            event.setNama(dataProduk.getNama());
            event.setHarga(dataProduk.getHarga());
            event.setDeskripsi(dataProduk.getDeskripsi());
            event.setJenisProduk(dataProduk.getJenisProduk());

            String message = objectMapper.writeValueAsString(event);

            rabbitTemplate.convertAndSend("produkQueue", message);

            System.out.println(
                    "Event produk terkirim: " + action
                    + ", ID: " + dataProduk.getId());

        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                    "Gagal mengubah event produk menjadi JSON", e);
        }
    }
}
