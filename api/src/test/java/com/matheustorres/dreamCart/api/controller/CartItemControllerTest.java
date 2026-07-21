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
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.matheustorres.dreamCart.api.config.WebConfig;
import com.matheustorres.dreamCart.api.dto.response.CartItemResponseDTO;
import com.matheustorres.dreamCart.api.dto.response.CategoryResponseDTO;
import com.matheustorres.dreamCart.api.dto.response.ProductResponseDTO;
import com.matheustorres.dreamCart.api.mapper.CartItemMapper;
import com.matheustorres.dreamCart.domain.exception.ResourceNotFoundException;
import com.matheustorres.dreamCart.domain.model.CartItem;
import com.matheustorres.dreamCart.domain.service.CartItemService;

@WebMvcTest(CartItemController.class)
@Import(WebConfig.class)
@AutoConfigureMockMvc(addFilters = false)
@WithMockUser(roles = "ADMIN")
class CartItemControllerTest extends AbstractControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CartItemService cartItemService;

    @MockitoBean
    private CartItemMapper cartItemMapper;

    private CartItemResponseDTO responseDTO() {
        CategoryResponseDTO category = CategoryResponseDTO.builder().id(1L).name("Eletrônicos").build();
        ProductResponseDTO product = new ProductResponseDTO(1L, "Notebook", "Dell", BigDecimal.valueOf(1500), 10,
                "Notebook gamer", category);
        return CartItemResponseDTO.builder()
                .id(1L)
                .quantity(2)
                .unitPrice(BigDecimal.valueOf(1500))
                .totalPrice(BigDecimal.valueOf(3000))
                .product(product)
                .cartId(1L)
                .build();
    }

    @Test
    void findAllReturnsPageOfCartItems() throws Exception {
        CartItem cartItem = new CartItem();
        CartItemResponseDTO responseDTO = responseDTO();

        given(cartItemService.findAll(any())).willReturn(new PageImpl<>(List.of(cartItem)));
        given(cartItemMapper.toResponseDTO(cartItem)).willReturn(responseDTO);

        mockMvc.perform(get("/api/cart-items"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].product.name").value("Notebook"));
    }

    @Test
    void findByIdReturnsCartItemWhenFound() throws Exception {
        CartItem cartItem = new CartItem();
        CartItemResponseDTO responseDTO = responseDTO();

        given(cartItemService.findById(1L)).willReturn(cartItem);
        given(cartItemMapper.toResponseDTO(cartItem)).willReturn(responseDTO);

        mockMvc.perform(get("/api/cart-items/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.quantity").value(2))
                .andExpect(jsonPath("$.cartId").value(1));
    }

    @Test
    void findByIdReturnsNotFoundWhenMissing() throws Exception {
        given(cartItemService.findById(99L))
                .willThrow(new ResourceNotFoundException("Item do carrinho não encontrado com id: 99"));

        mockMvc.perform(get("/api/cart-items/{id}", 99L))
                .andExpect(status().isNotFound());
    }

    @Test
    void createReturnsCreatedCartItem() throws Exception {
        CartItem created = new CartItem();
        CartItemResponseDTO responseDTO = responseDTO();

        given(cartItemMapper.toEntity(any())).willReturn(new CartItem());
        given(cartItemService.create(any(), eq(1L), eq(1L))).willReturn(created);
        given(cartItemMapper.toResponseDTO(created)).willReturn(responseDTO);

        mockMvc.perform(post("/api/cart-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cartId\":1,\"productId\":1,\"quantity\":2}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.quantity").value(2));
    }

    @Test
    void createReturnsBadRequestWhenQuantityIsZero() throws Exception {
        mockMvc.perform(post("/api/cart-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cartId\":1,\"productId\":1,\"quantity\":0}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createReturnsBadRequestWhenCartIdIsMissing() throws Exception {
        mockMvc.perform(post("/api/cart-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":1,\"quantity\":2}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateReturnsUpdatedCartItem() throws Exception {
        CartItem updated = new CartItem();
        CartItemResponseDTO responseDTO = responseDTO();

        given(cartItemService.update(eq(1L), eq(5))).willReturn(updated);
        given(cartItemMapper.toResponseDTO(updated)).willReturn(responseDTO);

        mockMvc.perform(put("/api/cart-items/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":5}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void updateReturnsBadRequestWhenQuantityIsZero() throws Exception {
        mockMvc.perform(put("/api/cart-items/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":0}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/cart-items/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(cartItemService).delete(1L);
    }
}
