package com.gibran.produk.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class JenisProduk {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String jenis;

    public JenisProduk() {
    }

    public JenisProduk(String jenis) {
        this.jenis = jenis;
    }

    public Long getId() {
        return id;
    }

    public String getJenis() {
        return jenis;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setJenis(String jenis) {
        this.jenis = jenis;
    }
}