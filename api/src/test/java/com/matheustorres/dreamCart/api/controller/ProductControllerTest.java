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

import java.math.BigDecimal;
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
import com.matheustorres.dreamCart.api.dto.response.ProductResponseDTO;
import com.matheustorres.dreamCart.api.mapper.ProductMapper;
import com.matheustorres.dreamCart.domain.exception.ResourceNotFoundException;
import com.matheustorres.dreamCart.domain.model.Product;
import com.matheustorres.dreamCart.domain.service.ProductService;

@WebMvcTest(ProductController.class)
@Import(WebConfig.class)
@AutoConfigureMockMvc
@WithMockUser(roles = "ADMIN")
class ProductControllerTest extends AbstractControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private ProductMapper productMapper;

    private static final String REQUEST_JSON = """
            {"name":"Notebook","brand":"Dell","price":1500.00,"inventory":10,"description":"Notebook gamer","categoryId":1}
            """;

    private ProductResponseDTO responseDTO() {
        CategoryResponseDTO category = CategoryResponseDTO.builder().id(1L).name("Eletrônicos").build();
        return new ProductResponseDTO(1L, "Notebook", "Dell", BigDecimal.valueOf(1500), 10, "Notebook gamer",
                category, List.of());
    }

    @Test
    void findAllReturnsPageOfProducts() throws Exception {
        Product product = new Product();
        product.setId(1L);
        ProductResponseDTO responseDTO = responseDTO();

        given(productService.findAll(any())).willReturn(new PageImpl<>(List.of(product)));
        given(productMapper.toResponseDTO(product)).willReturn(responseDTO);

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Notebook"))
                .andExpect(jsonPath("$.content[0].category.name").value("Eletrônicos"));
    }

    @Test
    void findByIdReturnsProductWhenFound() throws Exception {
        Product product = new Product();
        product.setId(1L);
        ProductResponseDTO responseDTO = responseDTO();

        given(productService.findById(1L)).willReturn(product);
        given(productMapper.toResponseDTO(product)).willReturn(responseDTO);

        mockMvc.perform(get("/api/products/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Notebook"));
    }

    @Test
    void findByIdReturnsNotFoundWhenMissing() throws Exception {
        given(productService.findById(99L))
                .willThrow(new ResourceNotFoundException("Produto não encontrado com id: 99"));

        mockMvc.perform(get("/api/products/{id}", 99L))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithAnonymousUser
    void findAllAsAnonymousReturnsOk() throws Exception {
        given(productService.findAll(any())).willReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk());
    }

    @Test
    @WithAnonymousUser
    void createAsAnonymousReturnsUnauthorized() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createReturnsCreatedProduct() throws Exception {
        Product created = new Product();
        created.setId(1L);
        ProductResponseDTO responseDTO = responseDTO();

        given(productMapper.toEntity(any())).willReturn(new Product());
        given(productService.create(any(), eq(1L))).willReturn(created);
        given(productMapper.toResponseDTO(created)).willReturn(responseDTO);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Notebook"));
    }

    @Test
    void createReturnsBadRequestWhenNameIsBlank() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","price":100,"inventory":1,"categoryId":1}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateReturnsUpdatedProduct() throws Exception {
        Product updated = new Product();
        updated.setId(1L);
        ProductResponseDTO responseDTO = responseDTO();

        given(productMapper.toEntity(any())).willReturn(new Product());
        given(productService.update(eq(1L), any(), eq(1L))).willReturn(updated);
        given(productMapper.toResponseDTO(updated)).willReturn(responseDTO);

        mockMvc.perform(put("/api/products/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Notebook"));
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/products/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(productService).delete(1L);
    }

    @Test
    void getProductByBrandAndNameReturnsPage() throws Exception {
        Product product = new Product();
        ProductResponseDTO responseDTO = responseDTO();

        given(productService.getProductByBrandAndName(eq("Dell"), eq("Notebook"), any()))
                .willReturn(new PageImpl<>(List.of(product)));
        given(productMapper.toResponseDTO(product)).willReturn(responseDTO);

        mockMvc.perform(get("/api/products/search/brand-and-name")
                        .param("brand", "Dell")
                        .param("name", "Notebook"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Notebook"));
    }

    @Test
    void getProductByCategoryAndBrandReturnsPage() throws Exception {
        Product product = new Product();
        ProductResponseDTO responseDTO = responseDTO();

        given(productService.getProductByCategoryAndBrand(eq(1L), eq("Dell"), any()))
                .willReturn(new PageImpl<>(List.of(product)));
        given(productMapper.toResponseDTO(product)).willReturn(responseDTO);

        mockMvc.perform(get("/api/products/search/category-and-brand")
                        .param("categoryId", "1")
                        .param("brand", "Dell"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Notebook"));
    }

    @Test
    void getProductByNameReturnsPage() throws Exception {
        Product product = new Product();
        ProductResponseDTO responseDTO = responseDTO();

        given(productService.getProductByName(eq("Note"), any())).willReturn(new PageImpl<>(List.of(product)));
        given(productMapper.toResponseDTO(product)).willReturn(responseDTO);

        mockMvc.perform(get("/api/products/search/name").param("name", "Note"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Notebook"));
    }

    @Test
    void findProductByBrandReturnsPage() throws Exception {
        Product product = new Product();
        ProductResponseDTO responseDTO = responseDTO();

        given(productService.findProductByBrand(eq("Dell"), any())).willReturn(new PageImpl<>(List.of(product)));
        given(productMapper.toResponseDTO(product)).willReturn(responseDTO);

        mockMvc.perform(get("/api/products/search/brand").param("brand", "Dell"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Notebook"));
    }

    @Test
    void findProductByCategoryReturnsPage() throws Exception {
        Product product = new Product();
        ProductResponseDTO responseDTO = responseDTO();

        given(productService.findProductByCategory(eq(1L), any())).willReturn(new PageImpl<>(List.of(product)));
        given(productMapper.toResponseDTO(product)).willReturn(responseDTO);

        mockMvc.perform(get("/api/products/search/category").param("categoryId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Notebook"));
    }

    @Test
    void countProductsByBrandAndNameReturnsCount() throws Exception {
        given(productService.countProductsByBrandAndName("Dell", "Notebook")).willReturn(3L);

        mockMvc.perform(get("/api/products/count")
                        .param("brand", "Dell")
                        .param("name", "Notebook"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(3));
    }
}
