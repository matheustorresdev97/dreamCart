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
import java.time.LocalDate;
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
import com.matheustorres.dreamCart.api.dto.response.OrderResponseDTO;
import com.matheustorres.dreamCart.api.dto.response.UserResponseDTO;
import com.matheustorres.dreamCart.api.mapper.OrderMapper;
import com.matheustorres.dreamCart.domain.enums.OrderStatus;
import com.matheustorres.dreamCart.domain.exception.ResourceNotFoundException;
import com.matheustorres.dreamCart.domain.model.Order;
import com.matheustorres.dreamCart.domain.service.OrderService;

@WebMvcTest(OrderController.class)
@Import(WebConfig.class)
@AutoConfigureMockMvc(addFilters = false)
@WithMockUser(roles = "ADMIN")
class OrderControllerTest extends AbstractControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @MockitoBean
    private OrderMapper orderMapper;

    private OrderResponseDTO responseDTO() {
        UserResponseDTO user = UserResponseDTO.builder()
                .id(1L)
                .firstName("Matheus")
                .lastName("Torres")
                .email("matheus@email.com")
                .build();
        return OrderResponseDTO.builder()
                .id(1L)
                .orderDate(LocalDate.now())
                .totalAmount(BigDecimal.ZERO)
                .orderStatus(OrderStatus.PENDING)
                .user(user)
                .items(List.of())
                .build();
    }

    @Test
    void findAllReturnsPageOfOrders() throws Exception {
        Order order = new Order();
        OrderResponseDTO responseDTO = responseDTO();

        given(orderService.findAll(any())).willReturn(new PageImpl<>(List.of(order)));
        given(orderMapper.toResponseDTO(order)).willReturn(responseDTO);

        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].orderStatus").value("PENDING"));
    }

    @Test
    void findByIdReturnsOrderWhenFound() throws Exception {
        Order order = new Order();
        OrderResponseDTO responseDTO = responseDTO();

        given(orderService.findById(1L)).willReturn(order);
        given(orderMapper.toResponseDTO(order)).willReturn(responseDTO);

        mockMvc.perform(get("/api/orders/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.user.email").value("matheus@email.com"));
    }

    @Test
    void findByIdReturnsNotFoundWhenMissing() throws Exception {
        given(orderService.findById(99L))
                .willThrow(new ResourceNotFoundException("Pedido não encontrado com id: 99"));

        mockMvc.perform(get("/api/orders/{id}", 99L))
                .andExpect(status().isNotFound());
    }

    @Test
    void findByUserIdReturnsPageOfOrders() throws Exception {
        Order order = new Order();
        OrderResponseDTO responseDTO = responseDTO();

        given(orderService.findByUserId(eq(1L), any())).willReturn(new PageImpl<>(List.of(order)));
        given(orderMapper.toResponseDTO(order)).willReturn(responseDTO);

        mockMvc.perform(get("/api/orders/user/{userId}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].user.id").value(1));
    }

    @Test
    void createReturnsCreatedOrder() throws Exception {
        Order created = new Order();
        OrderResponseDTO responseDTO = responseDTO();

        given(orderMapper.toEntity(any())).willReturn(new Order());
        given(orderService.create(any(), eq(1L))).willReturn(created);
        given(orderMapper.toResponseDTO(created)).willReturn(responseDTO);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.orderStatus").value("PENDING"));
    }

    @Test
    void createReturnsBadRequestWhenUserIdIsMissing() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateStatusReturnsUpdatedOrder() throws Exception {
        Order updated = new Order();
        OrderResponseDTO responseDTO = OrderResponseDTO.builder()
                .id(1L)
                .orderDate(LocalDate.now())
                .totalAmount(BigDecimal.ZERO)
                .orderStatus(OrderStatus.SHIPPED)
                .user(responseDTO().user())
                .items(List.of())
                .build();

        given(orderService.updateStatus(eq(1L), eq(OrderStatus.SHIPPED))).willReturn(updated);
        given(orderMapper.toResponseDTO(updated)).willReturn(responseDTO);

        mockMvc.perform(put("/api/orders/{id}/status", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"SHIPPED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderStatus").value("SHIPPED"));
    }

    @Test
    void updateStatusReturnsBadRequestWhenStatusIsMissing() throws Exception {
        mockMvc.perform(put("/api/orders/{id}/status", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/orders/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(orderService).delete(1L);
    }
}
