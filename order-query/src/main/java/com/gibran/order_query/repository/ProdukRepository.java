
package com.gibran.order_query.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.gibran.order_query.entity.Produk;

public interface ProdukRepository
        extends JpaRepository<Produk, Long> {
}
