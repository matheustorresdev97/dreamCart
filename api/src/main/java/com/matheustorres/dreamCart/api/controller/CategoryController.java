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

import com.matheustorres.dreamCart.api.dto.request.CategoryRequestDTO;
import com.matheustorres.dreamCart.api.dto.response.CategoryResponseDTO;
import com.matheustorres.dreamCart.api.mapper.CategoryMapper;
import com.matheustorres.dreamCart.domain.model.Category;
import com.matheustorres.dreamCart.domain.service.CategoryService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Categories", description = "Catálogo de categorias - leitura pública, escrita restrita a ADMIN")
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;
    private final CategoryMapper categoryMapper;

    @Operation(summary = "Listar categorias", description = "Público, não requer autenticação.")
    @GetMapping
    public ResponseEntity<Page<CategoryResponseDTO>> findAll(Pageable pageable) {
        Page<CategoryResponseDTO> categories = categoryService.findAll(pageable).map(categoryMapper::toResponseDTO);
        return ResponseEntity.ok(categories);
    }

    @Operation(summary = "Buscar categoria por id", description = "Público, não requer autenticação.")
    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(categoryMapper.toResponseDTO(categoryService.findById(id)));
    }

    @Operation(summary = "Buscar categoria por nome exato", description = "Público, não requer autenticação.")
    @GetMapping("/search")
    public ResponseEntity<CategoryResponseDTO> findByName(@RequestParam String name) {
        return ResponseEntity.ok(categoryMapper.toResponseDTO(categoryService.findByName(name)));
    }

    @Operation(summary = "Criar categoria", description = "Requer ADMIN.")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<CategoryResponseDTO> create(@Valid @RequestBody CategoryRequestDTO request) {
        Category created = categoryService.create(categoryMapper.toEntity(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryMapper.toResponseDTO(created));
    }

    @Operation(summary = "Atualizar categoria", description = "Requer ADMIN.")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponseDTO> update(@PathVariable Long id,
            @Valid @RequestBody CategoryRequestDTO request) {
        Category updated = categoryService.update(id, categoryMapper.toEntity(request));
        return ResponseEntity.ok(categoryMapper.toResponseDTO(updated));
    }

    @Operation(summary = "Excluir categoria", description = "Requer ADMIN.")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
