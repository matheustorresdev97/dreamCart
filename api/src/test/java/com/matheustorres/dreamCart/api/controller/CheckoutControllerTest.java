package com.matheustorres.dreamCart.api.controller;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.matheustorres.dreamCart.api.config.WebConfig;
import com.matheustorres.dreamCart.api.dto.response.OrderResponseDTO;
import com.matheustorres.dreamCart.api.dto.response.UserResponseDTO;
import com.matheustorres.dreamCart.api.mapper.OrderMapper;
import com.matheustorres.dreamCart.domain.enums.OrderStatus;
import com.matheustorres.dreamCart.domain.exception.EmptyCartException;
import com.matheustorres.dreamCart.domain.exception.InsufficientStockException;
import com.matheustorres.dreamCart.domain.exception.ResourceNotFoundException;
import com.matheustorres.dreamCart.domain.model.Order;
import com.matheustorres.dreamCart.domain.service.CheckoutService;

@WebMvcTest(CheckoutController.class)
@Import(WebConfig.class)
@AutoConfigureMockMvc(addFilters = false)
@WithMockUser(roles = "ADMIN")
class CheckoutControllerTest extends AbstractControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CheckoutService checkoutService;

    @MockitoBean
    private OrderMapper orderMapper;

    @Test
    void checkoutReturnsCreatedOrder() throws Exception {
        Order order = new Order();
        UserResponseDTO user = UserResponseDTO.builder()
                .id(1L)
                .firstName("Matheus")
                .lastName("Torres")
                .email("matheus@email.com")
                .build();
        OrderResponseDTO responseDTO = OrderResponseDTO.builder()
                .id(1L)
                .orderDate(LocalDate.now())
                .totalAmount(BigDecimal.valueOf(100))
                .orderStatus(OrderStatus.PENDING)
                .user(user)
                .items(List.of())
                .build();

        given(checkoutService.checkout(1L)).willReturn(order);
        given(orderMapper.toResponseDTO(order)).willReturn(responseDTO);

        mockMvc.perform(post("/api/checkout/{userId}", 1L))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.orderStatus").value("PENDING"));
    }

    @Test
    void checkoutReturnsConflictWhenCartIsEmpty() throws Exception {
        given(checkoutService.checkout(1L))
                .willThrow(new EmptyCartException("Carrinho vazio, não é possível finalizar a compra"));

        mockMvc.perform(post("/api/checkout/{userId}", 1L))
                .andExpect(status().isConflict());
    }

    @Test
    void checkoutReturnsConflictWhenStockIsInsufficient() throws Exception {
        given(checkoutService.checkout(1L))
                .willThrow(new InsufficientStockException("Estoque insuficiente para o produto: Notebook"));

        mockMvc.perform(post("/api/checkout/{userId}", 1L))
                .andExpect(status().isConflict());
    }

    @Test
    void checkoutReturnsNotFoundWhenCartMissing() throws Exception {
        given(checkoutService.checkout(99L))
                .willThrow(new ResourceNotFoundException("Carrinho não encontrado para o usuário: 99"));

        mockMvc.perform(post("/api/checkout/{userId}", 99L))
                .andExpect(status().isNotFound());
    }
}
