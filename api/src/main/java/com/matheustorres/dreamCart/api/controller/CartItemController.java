package com.matheustorres.dreamCart.api.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.matheustorres.dreamCart.api.dto.request.CartItemRequestDTO;
import com.matheustorres.dreamCart.api.dto.request.CartItemUpdateRequestDTO;
import com.matheustorres.dreamCart.api.dto.response.CartItemResponseDTO;
import com.matheustorres.dreamCart.api.mapper.CartItemMapper;
import com.matheustorres.dreamCart.domain.model.CartItem;
import com.matheustorres.dreamCart.domain.service.CartItemService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/cart-items")
@RequiredArgsConstructor
public class CartItemController {

    private final CartItemService cartItemService;
    private final CartItemMapper cartItemMapper;

    @GetMapping
    public ResponseEntity<Page<CartItemResponseDTO>> findAll(Pageable pageable) {
        Page<CartItemResponseDTO> items = cartItemService.findAll(pageable).map(cartItemMapper::toResponseDTO);
        return ResponseEntity.ok(items);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CartItemResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(cartItemMapper.toResponseDTO(cartItemService.findById(id)));
    }

    @PostMapping
    public ResponseEntity<CartItemResponseDTO> create(@Valid @RequestBody CartItemRequestDTO request) {
        CartItem created = cartItemService.create(cartItemMapper.toEntity(request), request.cartId(),
                request.productId());
        return ResponseEntity.status(HttpStatus.CREATED).body(cartItemMapper.toResponseDTO(created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CartItemResponseDTO> update(@PathVariable Long id,
            @Valid @RequestBody CartItemUpdateRequestDTO request) {
        CartItem updated = cartItemService.update(id, request.quantity());
        return ResponseEntity.ok(cartItemMapper.toResponseDTO(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        cartItemService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
