package com.matheustorres.dreamCart.api.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.matheustorres.dreamCart.api.dto.response.OrderResponseDTO;
import com.matheustorres.dreamCart.api.mapper.OrderMapper;
import com.matheustorres.dreamCart.domain.model.Order;
import com.matheustorres.dreamCart.domain.service.CheckoutService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "Checkout", description = "Fecha o carrinho do usuário e gera um pedido")
@RestController
@RequestMapping("/api/checkout")
@RequiredArgsConstructor
public class CheckoutController {

    private final CheckoutService checkoutService;
    private final OrderMapper orderMapper;

    @Operation(summary = "Fazer checkout do carrinho", description = "Requer ser o próprio usuário ou ADMIN. "
            + "Falha com 409 se o carrinho estiver vazio ou 409 se faltar estoque.")
    @PreAuthorize("hasRole('ADMIN') or #userId == principal.id")
    @PostMapping("/{userId}")
    public ResponseEntity<OrderResponseDTO> checkout(@PathVariable Long userId) {
        Order order = checkoutService.checkout(userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(orderMapper.toResponseDTO(order));
    }
}
