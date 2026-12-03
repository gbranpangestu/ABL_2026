package com.gibran.produk.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GenerationType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

@Entity
public class produk {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nama;
    private Double harga;
    private String deskripsi;
    private String jenis_produk;

    public produk() {
    }

    public produk(String nama, Double harga, String deskripsi, String jenis_produk) {
        this.nama = nama;
        this.harga = harga;
        this.deskripsi = deskripsi;
        this.jenis_produk = jenis_produk;
    }

    public Long getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public Double getHarga() {
        return harga;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public String getJenisProduk() {
        return jenis_produk;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public void setHarga(Double harga) {
        this.harga = harga;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public void setJenisProduk(String jenis_produk) {
        this.jenis_produk = jenis_produk;
    }
}