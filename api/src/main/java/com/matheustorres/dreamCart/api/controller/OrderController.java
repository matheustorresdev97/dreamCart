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

import com.matheustorres.dreamCart.api.dto.request.OrderRequestDTO;
import com.matheustorres.dreamCart.api.dto.request.OrderStatusUpdateRequestDTO;
import com.matheustorres.dreamCart.api.dto.response.OrderResponseDTO;
import com.matheustorres.dreamCart.api.mapper.OrderMapper;
import com.matheustorres.dreamCart.domain.model.Order;
import com.matheustorres.dreamCart.domain.service.OrderService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final OrderMapper orderMapper;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<Page<OrderResponseDTO>> findAll(Pageable pageable) {
        Page<OrderResponseDTO> orders = orderService.findAll(pageable).map(orderMapper::toResponseDTO);
        return ResponseEntity.ok(orders);
    }

    @PreAuthorize("hasRole('ADMIN') or @orderService.isOwner(#id, principal.id)")
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(orderMapper.toResponseDTO(orderService.findById(id)));
    }

    @PreAuthorize("hasRole('ADMIN') or #userId == principal.id")
    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<OrderResponseDTO>> findByUserId(@PathVariable Long userId, Pageable pageable) {
        Page<OrderResponseDTO> orders = orderService.findByUserId(userId, pageable).map(orderMapper::toResponseDTO);
        return ResponseEntity.ok(orders);
    }

    @PreAuthorize("hasRole('ADMIN') or #request.userId() == principal.id")
    @PostMapping
    public ResponseEntity<OrderResponseDTO> create(@Valid @RequestBody OrderRequestDTO request) {
        Order created = orderService.create(orderMapper.toEntity(request), request.userId());
        return ResponseEntity.status(HttpStatus.CREATED).body(orderMapper.toResponseDTO(created));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/status")
    public ResponseEntity<OrderResponseDTO> updateStatus(@PathVariable Long id,
            @Valid @RequestBody OrderStatusUpdateRequestDTO request) {
        Order updated = orderService.updateStatus(id, request.status());
        return ResponseEntity.ok(orderMapper.toResponseDTO(updated));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        orderService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
