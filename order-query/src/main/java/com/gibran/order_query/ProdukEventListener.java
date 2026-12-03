
package com.gibran.order_query;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gibran.order_query.entity.Produk;
import com.gibran.order_query.repository.ProdukRepository;
import com.gibran.order_query.vo.ProdukResponse;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ProdukEventListener {

    @Autowired
    private ProdukRepository produkRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @RabbitListener(queues = "produkQueue")
    public void receiveProdukEvent(String message) {

        try {
            ProdukResponse event =
                    objectMapper.readValue(message, ProdukResponse.class);

            // ID produk wajib tersedia
            if (event.getId() == null) {
                throw new IllegalArgumentException(
                        "ID produk tidak boleh kosong");
            }

            // Jika produk dihapus, hapus juga dari database Query
            if ("DELETE".equalsIgnoreCase(event.getAction())) {
                produkRepository.deleteById(event.getId());

                System.out.println(
                        "Produk dihapus dari database Query: "
                                + event.getId());
                return;
            }

            // Cari produk berdasarkan ID
            Produk produk = produkRepository.findById(event.getId())
                    .orElseGet(Produk::new);

            produk.setId(event.getId());
            produk.setNama(event.getNama());
            produk.setHarga(event.getHarga());
            produk.setDeskripsi(event.getDeskripsi());
            produk.setJenisProduk(event.getJenisProduk());

            produkRepository.save(produk);

            System.out.println(
                    "Produk berhasil disinkronkan: "
                            + event.getId()
                            + " - "
                            + event.getAction());

        } catch (Exception e) {
            System.err.println(
                    "Gagal memproses event produk: " + e.getMessage());

            throw new IllegalStateException(
                    "Pemrosesan event produk gagal", e);
        }
    }
}
