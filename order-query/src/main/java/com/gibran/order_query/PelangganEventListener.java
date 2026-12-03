
package com.gibran.order_query;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gibran.order_query.entity.Pelanggan;
import com.gibran.order_query.repository.PelangganRepository;
import com.gibran.order_query.vo.PelangganResponse;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PelangganEventListener {

    @Autowired
    private PelangganRepository pelangganRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @RabbitListener(queues = "pelangganQueue")
    public void receivePelangganEvent(String message) {

        try {
            PelangganResponse event =
                    objectMapper.readValue(
                            message, PelangganResponse.class);

            if (event.getId() == null) {
                throw new IllegalArgumentException(
                        "ID pelanggan tidak boleh kosong");
            }

            if ("DELETE".equalsIgnoreCase(event.getAction())) {
                pelangganRepository.deleteById(event.getId());

                System.out.println(
                        "Pelanggan dihapus dari database Query: "
                                + event.getId());
                return;
            }

            Pelanggan pelanggan =
                    pelangganRepository.findById(event.getId())
                            .orElseGet(Pelanggan::new);

            pelanggan.setId(event.getId());
            pelanggan.setNama(event.getNama());
            pelanggan.setAlamat(event.getAlamat());
            pelanggan.setNoHp(event.getNoHp());
            pelanggan.setJenisKelamin(event.getJenisKelamin());

            pelangganRepository.save(pelanggan);

            System.out.println(
                    "Pelanggan berhasil disinkronkan: "
                            + event.getId()
                            + " - " + event.getAction());

        } catch (Exception e) {
            System.err.println(
                    "Gagal memproses event pelanggan: "
                            + e.getMessage());

            throw new IllegalStateException(
                    "Pemrosesan event pelanggan gagal", e);
        }
    }
}
