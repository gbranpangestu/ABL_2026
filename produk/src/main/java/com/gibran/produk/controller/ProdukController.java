
package com.gibran.produk.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gibran.produk.entity.produk;
import com.gibran.produk.entity.JenisProduk;
import com.gibran.produk.repository.produkRepository;
import com.gibran.produk.services.JenisProdukServices;
import com.gibran.produk.services.produkServices;
//
@RestController
@RequestMapping("/api/produk")
public class ProdukController {

    @Autowired
    private produkRepository produkRepository;

    @Autowired
    private produkServices produkServices;

    @Autowired
    private JenisProdukServices jenisProdukServices;

    // Menampilkan semua produk
    @GetMapping
    public List<produk> getAllProduk() {
        return produkServices.getAllProduk();
    }

    // Menampilkan detail produk berdasarkan ID
    @GetMapping("/{id}")
    public ResponseEntity<produk> getProdukById(@PathVariable Long id) {
        produk dataProduk = produkServices.getProdukById(id);

        if (dataProduk != null) {
            return ResponseEntity.ok(dataProduk);
        }

        return ResponseEntity.notFound().build();
    }

    // Menambahkan produk
    @PostMapping
    public ResponseEntity<produk> createProduk(@RequestBody produk produk) {
        produk savedProduk = produkServices.saveProduk(produk);
        return ResponseEntity.ok(savedProduk);
    }

    // Mengubah produk berdasarkan ID
    @PutMapping("/{id}")
    public ResponseEntity<produk> updateProduk(
            @PathVariable Long id,
            @RequestBody produk produkBaru) {

        produk updatedProduk = produkServices.updateProduk(id, produkBaru);

        if (updatedProduk != null) {
            return ResponseEntity.ok(updatedProduk);
        }

        return ResponseEntity.notFound().build();
    }

    // Menghapus produk berdasarkan ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduk(@PathVariable Long id) {
        produk dataProduk = produkServices.getProdukById(id);

        if (dataProduk == null) {
            return ResponseEntity.notFound().build();
        }

        produkServices.deleteProduk(id);
        return ResponseEntity.noContent().build();
    }

    // Menampilkan semua jenis produk
    @GetMapping("/JenisProduk")
    public List<JenisProduk> getJenisProduk() {
        return jenisProdukServices.getAllJenisProduk();
    }

    // Menambahkan jenis produk
    @PostMapping("/JenisProduk")
    public ResponseEntity<JenisProduk> createJenisProduk(
            @RequestBody JenisProduk jenisProduk) {

        JenisProduk savedJenisProduk =
                jenisProdukServices.saveJenisProduk(jenisProduk);

        return ResponseEntity.ok(savedJenisProduk);
    }

    // Menampilkan jenis produk berdasarkan ID
    @GetMapping("/JenisProduk/{id}")
    public ResponseEntity<JenisProduk> getJenisProdukById(
            @PathVariable Long id) {

        JenisProduk jenisProduk =
                jenisProdukServices.getJenisProdukById(id);

        if (jenisProduk != null) {
            return ResponseEntity.ok(jenisProduk);
        }

        return ResponseEntity.notFound().build();
    }
}