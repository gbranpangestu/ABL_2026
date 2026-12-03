
package com.gibran.order_query.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.gibran.order_query.entity.Pelanggan;

public interface PelangganRepository
        extends JpaRepository<Pelanggan, Long> {
}
