package com.matheustorres.dreamCart.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.matheustorres.dreamCart.api.config.WebConfig;
import com.matheustorres.dreamCart.api.dto.response.CategoryResponseDTO;
import com.matheustorres.dreamCart.api.mapper.CategoryMapper;
import com.matheustorres.dreamCart.domain.exception.ResourceNotFoundException;
import com.matheustorres.dreamCart.domain.model.Category;
import com.matheustorres.dreamCart.domain.service.CategoryService;

@WebMvcTest(CategoryController.class)
@Import(WebConfig.class)
@AutoConfigureMockMvc
@WithMockUser(roles = "ADMIN")
class CategoryControllerTest extends AbstractControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoryService categoryService;

    @MockitoBean
    private CategoryMapper categoryMapper;

    @Test
    void findAllReturnsPageOfCategories() throws Exception {
        Category category = new Category();
        category.setId(1L);
        category.setName("Eletrônicos");
        CategoryResponseDTO responseDTO = CategoryResponseDTO.builder().id(1L).name("Eletrônicos").build();

        given(categoryService.findAll(any())).willReturn(new PageImpl<>(List.of(category)));
        given(categoryMapper.toResponseDTO(category)).willReturn(responseDTO);

        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Eletrônicos"));
    }

    @Test
    void findByIdReturnsCategoryWhenFound() throws Exception {
        Category category = new Category();
        category.setId(1L);
        category.setName("Eletrônicos");
        CategoryResponseDTO responseDTO = CategoryResponseDTO.builder().id(1L).name("Eletrônicos").build();

        given(categoryService.findById(1L)).willReturn(category);
        given(categoryMapper.toResponseDTO(category)).willReturn(responseDTO);

        mockMvc.perform(get("/api/categories/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Eletrônicos"));
    }

    @Test
    void findByIdReturnsNotFoundWhenMissing() throws Exception {
        given(categoryService.findById(99L))
                .willThrow(new ResourceNotFoundException("Categoria não encontrada com id: 99"));

        mockMvc.perform(get("/api/categories/{id}", 99L))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithAnonymousUser
    void findAllAsAnonymousReturnsOk() throws Exception {
        given(categoryService.findAll(any())).willReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk());
    }

    @Test
    @WithAnonymousUser
    void createAsAnonymousReturnsUnauthorized() throws Exception {
        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Eletrônicos\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void findByNameReturnsCategoryWhenFound() throws Exception {
        Category category = new Category();
        category.setName("Eletrônicos");
        CategoryResponseDTO responseDTO = CategoryResponseDTO.builder().id(1L).name("Eletrônicos").build();

        given(categoryService.findByName("Eletrônicos")).willReturn(category);
        given(categoryMapper.toResponseDTO(category)).willReturn(responseDTO);

        mockMvc.perform(get("/api/categories/search").param("name", "Eletrônicos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Eletrônicos"));
    }

    @Test
    void createReturnsCreatedCategory() throws Exception {
        Category created = new Category();
        created.setId(1L);
        created.setName("Eletrônicos");
        CategoryResponseDTO responseDTO = CategoryResponseDTO.builder().id(1L).name("Eletrônicos").build();

        given(categoryMapper.toEntity(any())).willReturn(new Category());
        given(categoryService.create(any())).willReturn(created);
        given(categoryMapper.toResponseDTO(created)).willReturn(responseDTO);

        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Eletrônicos\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Eletrônicos"));
    }

    @Test
    void createReturnsBadRequestWhenNameIsBlank() throws Exception {
        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateReturnsUpdatedCategory() throws Exception {
        Category updated = new Category();
        updated.setId(1L);
        updated.setName("Novo Nome");
        CategoryResponseDTO responseDTO = CategoryResponseDTO.builder().id(1L).name("Novo Nome").build();

        given(categoryMapper.toEntity(any())).willReturn(new Category());
        given(categoryService.update(eq(1L), any())).willReturn(updated);
        given(categoryMapper.toResponseDTO(updated)).willReturn(responseDTO);

        mockMvc.perform(put("/api/categories/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Novo Nome\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Novo Nome"));
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/categories/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(categoryService).delete(1L);
    }
}
