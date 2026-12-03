
package com.gibran.pelanggan.services;

import java.util.List;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gibran.pelanggan.entity.Pelanggan;
import com.gibran.pelanggan.repository.PelangganRepository;
import com.gibran.pelanggan.vo.PelangganEvent;

@Service
public class PelangganServices {

    @Autowired
    private PelangganRepository pelangganRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    public List<Pelanggan> getAllPelanggan() {
        return pelangganRepository.findAll();
    }

    public Pelanggan savePelanggan(Pelanggan pelanggan) {
        Pelanggan savedPelanggan =
                pelangganRepository.save(pelanggan);

        publishPelangganEvent("CREATE", savedPelanggan);

        return savedPelanggan;
    }

    public Pelanggan getPelangganById(Long id) {
        return pelangganRepository.findById(id).orElse(null);
    }

    // Memeriksa apakah ID pelanggan benar-benar ada.
    public boolean existsById(Long id) {
        return id != null
                && id > 0
                && pelangganRepository.existsById(id);
    }

    public void deletePelanggan(Long id) {
        Pelanggan existingPelanggan =
                pelangganRepository.findById(id).orElse(null);

        if (existingPelanggan != null) {
            publishPelangganEvent("DELETE", existingPelanggan);
            pelangganRepository.deleteById(id);
        }
    }

    public Pelanggan updatePelanggan(
            Long id, Pelanggan updatedPelanggan) {

        Pelanggan existingPelanggan =
                pelangganRepository.findById(id).orElse(null);

        if (existingPelanggan == null) {
            return null;
        }

        existingPelanggan.setNama(updatedPelanggan.getNama());
        existingPelanggan.setAlamat(updatedPelanggan.getAlamat());
        existingPelanggan.setJenisKelamin(
                updatedPelanggan.getJenisKelamin());
        existingPelanggan.setNoHp(updatedPelanggan.getNoHp());

        Pelanggan savedPelanggan =
                pelangganRepository.save(existingPelanggan);

        publishPelangganEvent("UPDATE", savedPelanggan);

        return savedPelanggan;
    }

    private void publishPelangganEvent(
            String action, Pelanggan pelanggan) {

        try {
            PelangganEvent event = new PelangganEvent();

            event.setAction(action);
            event.setId(pelanggan.getId());
            event.setNama(pelanggan.getNama());
            event.setAlamat(pelanggan.getAlamat());
            event.setJenisKelamin(pelanggan.getJenisKelamin());
            event.setNoHp(pelanggan.getNoHp());

            String message =
                    objectMapper.writeValueAsString(event);

            rabbitTemplate.convertAndSend(
                    "pelangganQueue", message);

        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                    "Gagal membuat event pelanggan", e);
        }
    }
}
