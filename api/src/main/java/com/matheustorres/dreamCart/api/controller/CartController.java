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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.matheustorres.dreamCart.api.dto.request.CartRequestDTO;
import com.matheustorres.dreamCart.api.dto.response.CartResponseDTO;
import com.matheustorres.dreamCart.api.mapper.CartMapper;
import com.matheustorres.dreamCart.domain.model.Cart;
import com.matheustorres.dreamCart.domain.service.CartService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Carts", description = "Carrinho de compras - dono do recurso ou ADMIN")
@RestController
@RequestMapping("/api/carts")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final CartMapper cartMapper;

    @Operation(summary = "Listar todos os carrinhos", description = "Requer ADMIN.")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<Page<CartResponseDTO>> findAll(Pageable pageable) {
        Page<CartResponseDTO> carts = cartService.findAll(pageable).map(cartMapper::toResponseDTO);
        return ResponseEntity.ok(carts);
    }

    @Operation(summary = "Buscar carrinho por id", description = "Requer ser o dono do carrinho ou ADMIN.")
    @PreAuthorize("hasRole('ADMIN') or @cartService.isOwner(#id, principal.id)")
    @GetMapping("/{id}")
    public ResponseEntity<CartResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(cartMapper.toResponseDTO(cartService.findById(id)));
    }

    @Operation(summary = "Buscar carrinho pelo id do usuário", description = "Requer ser o próprio usuário ou "
            + "ADMIN.")
    @PreAuthorize("hasRole('ADMIN') or #userId == principal.id")
    @GetMapping("/user/{userId}")
    public ResponseEntity<CartResponseDTO> findByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(cartMapper.toResponseDTO(cartService.findByUserId(userId)));
    }

    @Operation(summary = "Criar carrinho", description = "Requer que o userId do corpo seja o próprio usuário ou "
            + "ADMIN.")
    @PreAuthorize("hasRole('ADMIN') or #request.userId() == principal.id")
    @PostMapping
    public ResponseEntity<CartResponseDTO> create(@Valid @RequestBody CartRequestDTO request) {
        Cart created = cartService.create(cartMapper.toEntity(request), request.userId());
        return ResponseEntity.status(HttpStatus.CREATED).body(cartMapper.toResponseDTO(created));
    }

    @Operation(summary = "Excluir carrinho", description = "Requer ser o dono do carrinho ou ADMIN.")
    @PreAuthorize("hasRole('ADMIN') or @cartService.isOwner(#id, principal.id)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        cartService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
