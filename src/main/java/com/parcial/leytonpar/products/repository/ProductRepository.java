package com.parcial.leytonpar.products.repository;

import com.parcial.leytonpar.products.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
    long countByActiveTrue();
}
