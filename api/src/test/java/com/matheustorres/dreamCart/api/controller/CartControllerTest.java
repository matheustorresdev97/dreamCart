package com.matheustorres.dreamCart.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
import com.matheustorres.dreamCart.api.dto.response.CartResponseDTO;
import com.matheustorres.dreamCart.api.dto.response.UserResponseDTO;
import com.matheustorres.dreamCart.api.mapper.CartMapper;
import com.matheustorres.dreamCart.domain.exception.ResourceNotFoundException;
import com.matheustorres.dreamCart.domain.model.Cart;
import com.matheustorres.dreamCart.domain.service.CartService;
import com.matheustorres.dreamCart.infra.security.WithMockAppUser;

@WebMvcTest(CartController.class)
@Import(WebConfig.class)
@AutoConfigureMockMvc
@WithMockUser(roles = "ADMIN")
class CartControllerTest extends AbstractControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean(name = "cartService")
    private CartService cartService;

    @MockitoBean
    private CartMapper cartMapper;

    private CartResponseDTO responseDTO() {
        UserResponseDTO user = UserResponseDTO.builder()
                .id(1L)
                .firstName("Matheus")
                .lastName("Torres")
                .email("matheus@email.com")
                .build();
        return CartResponseDTO.builder()
                .id(1L)
                .totalAmount(BigDecimal.ZERO)
                .user(user)
                .items(List.of())
                .build();
    }

    @Test
    void findAllReturnsPageOfCarts() throws Exception {
        Cart cart = new Cart();
        CartResponseDTO responseDTO = responseDTO();

        given(cartService.findAll(any())).willReturn(new PageImpl<>(List.of(cart)));
        given(cartMapper.toResponseDTO(cart)).willReturn(responseDTO);

        mockMvc.perform(get("/api/carts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].user.email").value("matheus@email.com"));
    }

    @Test
    void findByIdReturnsCartWhenFound() throws Exception {
        Cart cart = new Cart();
        CartResponseDTO responseDTO = responseDTO();

        given(cartService.findById(1L)).willReturn(cart);
        given(cartMapper.toResponseDTO(cart)).willReturn(responseDTO);

        mockMvc.perform(get("/api/carts/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.user.firstName").value("Matheus"));
    }

    @Test
    @WithMockAppUser(id = 5L, roles = "USER")
    void findByIdAsOwnerReturnsCart() throws Exception {
        Cart cart = new Cart();
        CartResponseDTO responseDTO = responseDTO();

        given(cartService.isOwner(1L, 5L)).willReturn(true);
        given(cartService.findById(1L)).willReturn(cart);
        given(cartMapper.toResponseDTO(cart)).willReturn(responseDTO);

        mockMvc.perform(get("/api/carts/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @WithMockAppUser(id = 99L, roles = "USER")
    void findByIdAsNonOwnerReturnsForbidden() throws Exception {
        given(cartService.isOwner(1L, 99L)).willReturn(false);

        mockMvc.perform(get("/api/carts/{id}", 1L))
                .andExpect(status().isForbidden());
    }

    @Test
    void findByIdReturnsNotFoundWhenMissing() throws Exception {
        given(cartService.findById(99L))
                .willThrow(new ResourceNotFoundException("Carrinho não encontrado com id: 99"));

        mockMvc.perform(get("/api/carts/{id}", 99L))
                .andExpect(status().isNotFound());
    }

    @Test
    void findByUserIdReturnsCartWhenFound() throws Exception {
        Cart cart = new Cart();
        CartResponseDTO responseDTO = responseDTO();

        given(cartService.findByUserId(1L)).willReturn(cart);
        given(cartMapper.toResponseDTO(cart)).willReturn(responseDTO);

        mockMvc.perform(get("/api/carts/user/{userId}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.id").value(1));
    }

    @Test
    void findByUserIdReturnsNotFoundWhenMissing() throws Exception {
        given(cartService.findByUserId(99L))
                .willThrow(new ResourceNotFoundException("Carrinho não encontrado para o usuário: 99"));

        mockMvc.perform(get("/api/carts/user/{userId}", 99L))
                .andExpect(status().isNotFound());
    }

    @Test
    void createReturnsCreatedCart() throws Exception {
        Cart created = new Cart();
        CartResponseDTO responseDTO = responseDTO();

        given(cartMapper.toEntity(any())).willReturn(new Cart());
        given(cartService.create(any(), eq(1L))).willReturn(created);
        given(cartMapper.toResponseDTO(created)).willReturn(responseDTO);

        mockMvc.perform(post("/api/carts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.user.email").value("matheus@email.com"));
    }

    @Test
    void createReturnsBadRequestWhenUserIdIsMissing() throws Exception {
        mockMvc.perform(post("/api/carts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/carts/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(cartService).delete(1L);
    }
}
