package com.gibran.order.vo;

import com.gibran.order.entity.Order;

public class ResponseTemplate {

    Order order;

    produk produk;

    Pelanggan pelanggan;

    public ResponseTemplate() {

    }

    public ResponseTemplate(Order order, produk produk, Pelanggan pelanggan) {
        this.order = order;
        this.produk = produk;
        this.pelanggan = pelanggan;
    }

    public Order getOrder() {

        return order;

    }

    public void setOrder(Order order) {

        this.order = order;

    }

    public produk getProduk() {

        return produk;

    }

    public void setProduk(produk produk) {

        this.produk = produk;

    }

    public Pelanggan getPelanggan() {

        return pelanggan;

    }

    public void setPelanggan(Pelanggan pelanggan) {

        this.pelanggan = pelanggan;

    }

}