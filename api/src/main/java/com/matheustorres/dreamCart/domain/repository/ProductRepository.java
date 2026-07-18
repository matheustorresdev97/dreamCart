package com.matheustorres.dreamCart.domain.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.matheustorres.dreamCart.domain.model.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Page<Product> findByBrandAndNameAllIgnoreCase(String brand, String name, Pageable pageable);

    Page<Product> findByCategoryIdAndBrandIgnoreCase(Long categoryId, String brand, Pageable pageable);

    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Page<Product> findByBrandIgnoreCase(String brand, Pageable pageable);

    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);

    long countByBrandAndNameAllIgnoreCase(String brand, String name);
}
