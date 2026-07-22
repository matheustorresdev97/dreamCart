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
import org.springframework.web.bind.annotation.RestController;

import com.matheustorres.dreamCart.api.dto.request.OrderItemRequestDTO;
import com.matheustorres.dreamCart.api.dto.request.OrderItemUpdateRequestDTO;
import com.matheustorres.dreamCart.api.dto.response.OrderItemResponseDTO;
import com.matheustorres.dreamCart.api.mapper.OrderItemMapper;
import com.matheustorres.dreamCart.domain.model.OrderItem;
import com.matheustorres.dreamCart.domain.service.OrderItemService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Order Items", description = "Itens dentro de um pedido - dono do recurso ou ADMIN")
@RestController
@RequestMapping("/api/order-items")
@RequiredArgsConstructor
public class OrderItemController {

    private final OrderItemService orderItemService;
    private final OrderItemMapper orderItemMapper;

    @Operation(summary = "Listar todos os itens de pedido", description = "Requer ADMIN.")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<Page<OrderItemResponseDTO>> findAll(Pageable pageable) {
        Page<OrderItemResponseDTO> items = orderItemService.findAll(pageable).map(orderItemMapper::toResponseDTO);
        return ResponseEntity.ok(items);
    }

    @Operation(summary = "Buscar item de pedido por id", description = "Requer ser o dono do pedido ou ADMIN.")
    @PreAuthorize("hasRole('ADMIN') or @orderItemService.isOwner(#id, principal.id)")
    @GetMapping("/{id}")
    public ResponseEntity<OrderItemResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(orderItemMapper.toResponseDTO(orderItemService.findById(id)));
    }

    @Operation(summary = "Adicionar item ao pedido", description = "Requer ser o dono do pedido informado ou "
            + "ADMIN.")
    @PreAuthorize("hasRole('ADMIN') or @orderService.isOwner(#request.orderId(), principal.id)")
    @PostMapping
    public ResponseEntity<OrderItemResponseDTO> create(@Valid @RequestBody OrderItemRequestDTO request) {
        OrderItem created = orderItemService.create(orderItemMapper.toEntity(request), request.orderId(),
                request.productId());
        return ResponseEntity.status(HttpStatus.CREATED).body(orderItemMapper.toResponseDTO(created));
    }

    @Operation(summary = "Atualizar quantidade do item", description = "Requer ser o dono do pedido ou ADMIN.")
    @PreAuthorize("hasRole('ADMIN') or @orderItemService.isOwner(#id, principal.id)")
    @PutMapping("/{id}")
    public ResponseEntity<OrderItemResponseDTO> update(@PathVariable Long id,
            @Valid @RequestBody OrderItemUpdateRequestDTO request) {
        OrderItem updated = orderItemService.update(id, request.quantity());
        return ResponseEntity.ok(orderItemMapper.toResponseDTO(updated));
    }

    @Operation(summary = "Remover item do pedido", description = "Requer ser o dono do pedido ou ADMIN.")
    @PreAuthorize("hasRole('ADMIN') or @orderItemService.isOwner(#id, principal.id)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        orderItemService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
