package com.gibran.produk.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.gibran.produk.entity.produk;

@Repository
public interface produkRepository extends JpaRepository<produk, Long> {

}