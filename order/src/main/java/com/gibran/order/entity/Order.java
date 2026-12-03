
package com.gibran.order.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "produk_id")
    private Long produkId;

    @Column(name = "pelanggan_id")
    private Long pelangganId;

    private LocalDate tgl;

    private Integer jumlah;

    private Double total;

    public Order() {
    }

    public Order(Long produkId, Long pelangganId,
                 LocalDate tgl, Integer jumlah, Double total) {
        this.produkId = produkId;
        this.pelangganId = pelangganId;
        this.tgl = tgl;
        this.jumlah = jumlah;
        this.total = total;
    }

    public Long getId() {
        return id;
    }

    public Long getProdukId() {
        return produkId;
    }

    public Long getPelangganId() {
        return pelangganId;
    }

    public LocalDate getTgl() {
        return tgl;
    }

    public Integer getJumlah() {
        return jumlah;
    }

    public Double getTotal() {
        return total;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setProdukId(Long produkId) {
        this.produkId = produkId;
    }

    public void setPelangganId(Long pelangganId) {
        this.pelangganId = pelangganId;
    }

    public void setTgl(LocalDate tgl) {
        this.tgl = tgl;
    }

    public void setJumlah(Integer jumlah) {
        this.jumlah = jumlah;
    }

    public void setTotal(Double total) {
        this.total = total;
    }
}
