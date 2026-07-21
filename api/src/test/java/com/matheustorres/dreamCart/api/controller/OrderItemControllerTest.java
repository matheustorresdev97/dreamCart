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
import com.matheustorres.dreamCart.api.dto.response.CategoryResponseDTO;
import com.matheustorres.dreamCart.api.dto.response.OrderItemResponseDTO;
import com.matheustorres.dreamCart.api.dto.response.ProductResponseDTO;
import com.matheustorres.dreamCart.api.mapper.OrderItemMapper;
import com.matheustorres.dreamCart.domain.exception.ResourceNotFoundException;
import com.matheustorres.dreamCart.domain.model.OrderItem;
import com.matheustorres.dreamCart.domain.service.OrderItemService;

@WebMvcTest(OrderItemController.class)
@Import(WebConfig.class)
@AutoConfigureMockMvc(addFilters = false)
@WithMockUser(roles = "ADMIN")
class OrderItemControllerTest extends AbstractControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderItemService orderItemService;

    @MockitoBean
    private OrderItemMapper orderItemMapper;

    private OrderItemResponseDTO responseDTO() {
        CategoryResponseDTO category = CategoryResponseDTO.builder().id(1L).name("Eletrônicos").build();
        ProductResponseDTO product = new ProductResponseDTO(1L, "Notebook", "Dell", BigDecimal.valueOf(1500), 10,
                "Notebook gamer", category);
        return OrderItemResponseDTO.builder()
                .id(1L)
                .quantity(2)
                .price(BigDecimal.valueOf(1500))
                .product(product)
                .orderId(1L)
                .build();
    }

    @Test
    void findAllReturnsPageOfOrderItems() throws Exception {
        OrderItem orderItem = new OrderItem();
        OrderItemResponseDTO responseDTO = responseDTO();

        given(orderItemService.findAll(any())).willReturn(new PageImpl<>(List.of(orderItem)));
        given(orderItemMapper.toResponseDTO(orderItem)).willReturn(responseDTO);

        mockMvc.perform(get("/api/order-items"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].product.name").value("Notebook"));
    }

    @Test
    void findByIdReturnsOrderItemWhenFound() throws Exception {
        OrderItem orderItem = new OrderItem();
        OrderItemResponseDTO responseDTO = responseDTO();

        given(orderItemService.findById(1L)).willReturn(orderItem);
        given(orderItemMapper.toResponseDTO(orderItem)).willReturn(responseDTO);

        mockMvc.perform(get("/api/order-items/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.orderId").value(1));
    }

    @Test
    void findByIdReturnsNotFoundWhenMissing() throws Exception {
        given(orderItemService.findById(99L))
                .willThrow(new ResourceNotFoundException("Item do pedido não encontrado com id: 99"));

        mockMvc.perform(get("/api/order-items/{id}", 99L))
                .andExpect(status().isNotFound());
    }

    @Test
    void createReturnsCreatedOrderItem() throws Exception {
        OrderItem created = new OrderItem();
        OrderItemResponseDTO responseDTO = responseDTO();

        given(orderItemMapper.toEntity(any())).willReturn(new OrderItem());
        given(orderItemService.create(any(), eq(1L), eq(1L))).willReturn(created);
        given(orderItemMapper.toResponseDTO(created)).willReturn(responseDTO);

        mockMvc.perform(post("/api/order-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orderId\":1,\"productId\":1,\"quantity\":2}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.quantity").value(2));
    }

    @Test
    void createReturnsBadRequestWhenQuantityIsZero() throws Exception {
        mockMvc.perform(post("/api/order-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orderId\":1,\"productId\":1,\"quantity\":0}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createReturnsBadRequestWhenOrderIdIsMissing() throws Exception {
        mockMvc.perform(post("/api/order-items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":1,\"quantity\":2}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateReturnsUpdatedOrderItem() throws Exception {
        OrderItem updated = new OrderItem();
        OrderItemResponseDTO responseDTO = responseDTO();

        given(orderItemService.update(eq(1L), eq(5))).willReturn(updated);
        given(orderItemMapper.toResponseDTO(updated)).willReturn(responseDTO);

        mockMvc.perform(put("/api/order-items/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":5}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void updateReturnsBadRequestWhenQuantityIsZero() throws Exception {
        mockMvc.perform(put("/api/order-items/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":0}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/order-items/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(orderItemService).delete(1L);
    }
}
