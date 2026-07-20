package com.matheustorres.dreamCart.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.matheustorres.dreamCart.domain.exception.InsufficientStockException;
import com.matheustorres.dreamCart.domain.exception.ResourceNotFoundException;
import com.matheustorres.dreamCart.domain.model.Category;
import com.matheustorres.dreamCart.domain.model.Product;
import com.matheustorres.dreamCart.domain.repository.ProductRepository;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryService categoryService;

    @InjectMocks
    private ProductService productService;

    @Test
    void findAllReturnsPageFromRepository() {
        Product product = new Product();
        product.setId(1L);
        Pageable pageable = PageRequest.of(0, 10);
        when(productRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(product)));

        Page<Product> result = productService.findAll(pageable);

        assertThat(result.getContent()).containsExactly(product);
    }

    @Test
    void findByIdReturnsProductWhenFound() {
        Product product = new Product();
        product.setId(1L);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        Product result = productService.findById(1L);

        assertThat(result).isEqualTo(product);
    }

    @Test
    void findByIdThrowsWhenNotFound() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.findById(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void createResolvesCategoryAndSavesProduct() {
        Category category = new Category();
        category.setId(10L);
        Product product = new Product();
        product.setName("Notebook");
        when(categoryService.findById(10L)).thenReturn(category);
        when(productRepository.save(product)).thenReturn(product);

        Product result = productService.create(product, 10L);

        assertThat(result.getCategory()).isEqualTo(category);
        verify(productRepository).save(product);
    }

    @Test
    void updateChangesFieldsOfExistingProduct() {
        Product existing = new Product();
        existing.setId(1L);
        existing.setName("Antigo");
        existing.setBrand("MarcaAntiga");
        existing.setPrice(BigDecimal.TEN);
        existing.setInventory(5);
        existing.setDescription("Descrição antiga");

        Product changes = new Product();
        changes.setName("Novo");
        changes.setBrand("MarcaNova");
        changes.setPrice(BigDecimal.ONE);
        changes.setInventory(20);
        changes.setDescription("Descrição nova");

        Category category = new Category();
        category.setId(2L);

        when(productRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(categoryService.findById(2L)).thenReturn(category);
        when(productRepository.save(existing)).thenReturn(existing);

        Product result = productService.update(1L, changes, 2L);

        assertThat(result.getName()).isEqualTo("Novo");
        assertThat(result.getBrand()).isEqualTo("MarcaNova");
        assertThat(result.getPrice()).isEqualTo(BigDecimal.ONE);
        assertThat(result.getInventory()).isEqualTo(20);
        assertThat(result.getDescription()).isEqualTo("Descrição nova");
        assertThat(result.getCategory()).isEqualTo(category);
    }

    @Test
    void deleteRemovesExistingProduct() {
        Product existing = new Product();
        existing.setId(1L);
        when(productRepository.findById(1L)).thenReturn(Optional.of(existing));

        productService.delete(1L);

        verify(productRepository).delete(existing);
    }

    @Test
    void getProductByBrandAndNameDelegatesToRepository() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> page = new PageImpl<>(List.of(new Product()));
        when(productRepository.findByBrandAndNameAllIgnoreCase("Nike", "Air Max", pageable)).thenReturn(page);

        Page<Product> result = productService.getProductByBrandAndName("Nike", "Air Max", pageable);

        assertThat(result).isEqualTo(page);
    }

    @Test
    void getProductByCategoryAndBrandDelegatesToRepository() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> page = new PageImpl<>(List.of(new Product()));
        when(productRepository.findByCategoryIdAndBrandIgnoreCase(1L, "Nike", pageable)).thenReturn(page);

        Page<Product> result = productService.getProductByCategoryAndBrand(1L, "Nike", pageable);

        assertThat(result).isEqualTo(page);
    }

    @Test
    void getProductByNameDelegatesToRepository() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> page = new PageImpl<>(List.of(new Product()));
        when(productRepository.findByNameContainingIgnoreCase("Air", pageable)).thenReturn(page);

        Page<Product> result = productService.getProductByName("Air", pageable);

        assertThat(result).isEqualTo(page);
    }

    @Test
    void findProductByBrandDelegatesToRepository() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> page = new PageImpl<>(List.of(new Product()));
        when(productRepository.findByBrandIgnoreCase("Nike", pageable)).thenReturn(page);

        Page<Product> result = productService.findProductByBrand("Nike", pageable);

        assertThat(result).isEqualTo(page);
    }

    @Test
    void findProductByCategoryDelegatesToRepository() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> page = new PageImpl<>(List.of(new Product()));
        when(productRepository.findByCategoryId(1L, pageable)).thenReturn(page);

        Page<Product> result = productService.findProductByCategory(1L, pageable);

        assertThat(result).isEqualTo(page);
    }

    @Test
    void countProductsByBrandAndNameDelegatesToRepository() {
        when(productRepository.countByBrandAndNameAllIgnoreCase("Nike", "Air Max")).thenReturn(3L);

        long result = productService.countProductsByBrandAndName("Nike", "Air Max");

        assertThat(result).isEqualTo(3L);
    }

    @Test
    void decreaseInventoryReducesStockWhenAvailable() {
        Product product = new Product();
        product.setId(1L);
        product.setInventory(10);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);

        Product result = productService.decreaseInventory(1L, 4);

        assertThat(result.getInventory()).isEqualTo(6);
    }

    @Test
    void decreaseInventoryThrowsWhenStockIsInsufficient() {
        Product product = new Product();
        product.setId(1L);
        product.setInventory(2);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> productService.decreaseInventory(1L, 5))
                .isInstanceOf(InsufficientStockException.class);
    }
}
