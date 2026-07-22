package com.matheustorres.dreamCart.api.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.matheustorres.dreamCart.api.dto.request.ProductRequestDTO;
import com.matheustorres.dreamCart.api.dto.response.ProductResponseDTO;
import com.matheustorres.dreamCart.api.mapper.ProductMapper;
import com.matheustorres.dreamCart.domain.model.Product;
import com.matheustorres.dreamCart.domain.service.ProductService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Products", description = "Catálogo de produtos - leitura pública, escrita restrita a ADMIN")
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final ProductMapper productMapper;

    @Operation(summary = "Listar produtos", description = "Público, não requer autenticação.")
    @GetMapping
    public ResponseEntity<Page<ProductResponseDTO>> findAll(Pageable pageable) {
        Page<ProductResponseDTO> products = productService.findAll(pageable).map(productMapper::toResponseDTO);
        return ResponseEntity.ok(products);
    }

    @Operation(summary = "Buscar produto por id", description = "Público, não requer autenticação.")
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(productMapper.toResponseDTO(productService.findById(id)));
    }

    @Operation(summary = "Criar produto", description = "Requer ADMIN.")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ProductResponseDTO> create(@Valid @RequestBody ProductRequestDTO request) {
        Product created = productService.create(productMapper.toEntity(request), request.categoryId());
        return ResponseEntity.status(HttpStatus.CREATED).body(productMapper.toResponseDTO(created));
    }

    @Operation(summary = "Atualizar produto", description = "Requer ADMIN.")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDTO> update(@PathVariable Long id,
            @Valid @RequestBody ProductRequestDTO request) {
        Product updated = productService.update(id, productMapper.toEntity(request), request.categoryId());
        return ResponseEntity.ok(productMapper.toResponseDTO(updated));
    }

    @Operation(summary = "Excluir produto", description = "Requer ADMIN.")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Buscar por marca e nome", description = "Público, não requer autenticação.")
    @GetMapping("/search/brand-and-name")
    public ResponseEntity<Page<ProductResponseDTO>> getProductByBrandAndName(
            @RequestParam String brand, @RequestParam String name, Pageable pageable) {
        Page<ProductResponseDTO> products = productService.getProductByBrandAndName(brand, name, pageable)
                .map(productMapper::toResponseDTO);
        return ResponseEntity.ok(products);
    }

    @Operation(summary = "Buscar por categoria e marca", description = "Público, não requer autenticação.")
    @GetMapping("/search/category-and-brand")
    public ResponseEntity<Page<ProductResponseDTO>> getProductByCategoryAndBrand(
            @RequestParam Long categoryId, @RequestParam String brand, Pageable pageable) {
        Page<ProductResponseDTO> products = productService.getProductByCategoryAndBrand(categoryId, brand, pageable)
                .map(productMapper::toResponseDTO);
        return ResponseEntity.ok(products);
    }

    @Operation(summary = "Buscar por nome (parcial)", description = "Público, não requer autenticação.")
    @GetMapping("/search/name")
    public ResponseEntity<Page<ProductResponseDTO>> getProductByName(@RequestParam String name, Pageable pageable) {
        Page<ProductResponseDTO> products = productService.getProductByName(name, pageable)
                .map(productMapper::toResponseDTO);
        return ResponseEntity.ok(products);
    }

    @Operation(summary = "Buscar por marca", description = "Público, não requer autenticação.")
    @GetMapping("/search/brand")
    public ResponseEntity<Page<ProductResponseDTO>> findProductByBrand(@RequestParam String brand,
            Pageable pageable) {
        Page<ProductResponseDTO> products = productService.findProductByBrand(brand, pageable)
                .map(productMapper::toResponseDTO);
        return ResponseEntity.ok(products);
    }

    @Operation(summary = "Buscar por categoria", description = "Público, não requer autenticação.")
    @GetMapping("/search/category")
    public ResponseEntity<Page<ProductResponseDTO>> findProductByCategory(@RequestParam Long categoryId,
            Pageable pageable) {
        Page<ProductResponseDTO> products = productService.findProductByCategory(categoryId, pageable)
                .map(productMapper::toResponseDTO);
        return ResponseEntity.ok(products);
    }

    @Operation(summary = "Contar produtos por marca e nome", description = "Público, não requer autenticação.")
    @GetMapping("/count")
    public ResponseEntity<Long> countProductsByBrandAndName(@RequestParam String brand, @RequestParam String name) {
        return ResponseEntity.ok(productService.countProductsByBrandAndName(brand, name));
    }
}
