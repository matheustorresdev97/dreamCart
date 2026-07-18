package com.matheustorres.dreamCart.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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

import com.matheustorres.dreamCart.domain.exception.ResourceNotFoundException;
import com.matheustorres.dreamCart.domain.model.Category;
import com.matheustorres.dreamCart.domain.repository.CategoryRepository;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryService categoryService;

    @Test
    void findAllReturnsPageFromRepository() {
        Category category = new Category();
        category.setId(1L);
        category.setName("Eletrônicos");
        Pageable pageable = PageRequest.of(0, 10);
        when(categoryRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(category)));

        Page<Category> result = categoryService.findAll(pageable);

        assertThat(result.getContent()).containsExactly(category);
    }

    @Test
    void findByIdReturnsCategoryWhenFound() {
        Category category = new Category();
        category.setId(1L);
        category.setName("Eletrônicos");
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        Category result = categoryService.findById(1L);

        assertThat(result).isEqualTo(category);
    }

    @Test
    void findByIdThrowsWhenNotFound() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.findById(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void findByNameReturnsCategoryWhenFound() {
        Category category = new Category();
        category.setName("Eletrônicos");
        when(categoryRepository.findByName("Eletrônicos")).thenReturn(Optional.of(category));

        Category result = categoryService.findByName("Eletrônicos");

        assertThat(result).isEqualTo(category);
    }

    @Test
    void findByNameThrowsWhenNotFound() {
        when(categoryRepository.findByName("Inexistente")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.findByName("Inexistente"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void createSavesCategory() {
        Category category = new Category();
        category.setName("Eletrônicos");
        when(categoryRepository.save(category)).thenReturn(category);

        Category result = categoryService.create(category);

        assertThat(result).isEqualTo(category);
        verify(categoryRepository).save(category);
    }

    @Test
    void updateChangesNameOfExistingCategory() {
        Category existing = new Category();
        existing.setId(1L);
        existing.setName("Antigo");
        Category changes = new Category();
        changes.setName("Novo");
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(categoryRepository.save(existing)).thenReturn(existing);

        Category result = categoryService.update(1L, changes);

        assertThat(result.getName()).isEqualTo("Novo");
    }

    @Test
    void deleteRemovesExistingCategory() {
        Category existing = new Category();
        existing.setId(1L);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(existing));

        categoryService.delete(1L);

        verify(categoryRepository).delete(existing);
    }
}
