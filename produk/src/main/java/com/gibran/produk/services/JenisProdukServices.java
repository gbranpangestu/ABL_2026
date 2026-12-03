package com.gibran.produk.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.gibran.produk.entity.JenisProduk;
import com.gibran.produk.repository.JenisProdukRepository;

@Service
public class JenisProdukServices {

    @Autowired
    private JenisProdukRepository jenisProdukRepository;

    public List<JenisProduk> getAllJenisProduk() {
        return jenisProdukRepository.findAll();
    }

    public JenisProduk saveJenisProduk(JenisProduk jenisProduk) {
        return jenisProdukRepository.save(jenisProduk);
    }

    public JenisProduk getJenisProdukById(Long id) {
        return jenisProdukRepository.findById(id).orElse(null);
    }

    public void deleteJenisProduk(Long id) {
        jenisProdukRepository.deleteById(id);
    }
}