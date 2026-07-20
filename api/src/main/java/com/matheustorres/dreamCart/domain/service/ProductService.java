package com.matheustorres.dreamCart.domain.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.matheustorres.dreamCart.domain.exception.InsufficientStockException;
import com.matheustorres.dreamCart.domain.exception.ResourceNotFoundException;
import com.matheustorres.dreamCart.domain.model.Product;
import com.matheustorres.dreamCart.domain.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryService categoryService;

    public Page<Product> findAll(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado com id: " + id));
    }

    public Product create(Product product, Long categoryId) {
        product.setCategory(categoryService.findById(categoryId));
        return productRepository.save(product);
    }

    public Product update(Long id, Product product, Long categoryId) {
        Product existing = findById(id);
        existing.setName(product.getName());
        existing.setBrand(product.getBrand());
        existing.setPrice(product.getPrice());
        existing.setInventory(product.getInventory());
        existing.setDescription(product.getDescription());
        existing.setCategory(categoryService.findById(categoryId));
        return productRepository.save(existing);
    }

    public void delete(Long id) {
        Product existing = findById(id);
        productRepository.delete(existing);
    }

    public Product decreaseInventory(Long id, int quantity) {
        Product product = findById(id);
        if (product.getInventory() < quantity) {
            throw new InsufficientStockException("Estoque insuficiente para o produto: " + product.getName());
        }
        product.setInventory(product.getInventory() - quantity);
        return productRepository.save(product);
    }

    public Page<Product> getProductByBrandAndName(String brand, String name, Pageable pageable) {
        return productRepository.findByBrandAndNameAllIgnoreCase(brand, name, pageable);
    }

    public Page<Product> getProductByCategoryAndBrand(Long categoryId, String brand, Pageable pageable) {
        return productRepository.findByCategoryIdAndBrandIgnoreCase(categoryId, brand, pageable);
    }

    public Page<Product> getProductByName(String name, Pageable pageable) {
        return productRepository.findByNameContainingIgnoreCase(name, pageable);
    }

    public Page<Product> findProductByBrand(String brand, Pageable pageable) {
        return productRepository.findByBrandIgnoreCase(brand, pageable);
    }

    public Page<Product> findProductByCategory(Long categoryId, Pageable pageable) {
        return productRepository.findByCategoryId(categoryId, pageable);
    }

    public long countProductsByBrandAndName(String brand, String name) {
        return productRepository.countByBrandAndNameAllIgnoreCase(brand, name);
    }
}
