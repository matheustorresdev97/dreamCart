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

import com.matheustorres.dreamCart.api.dto.request.PasswordUpdateRequestDTO;
import com.matheustorres.dreamCart.api.dto.request.UserRequestDTO;
import com.matheustorres.dreamCart.api.dto.request.UserUpdateRequestDTO;
import com.matheustorres.dreamCart.api.dto.response.UserResponseDTO;
import com.matheustorres.dreamCart.api.mapper.UserMapper;
import com.matheustorres.dreamCart.domain.model.User;
import com.matheustorres.dreamCart.domain.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Users", description = "Gestão de contas de usuário (ações administrativas e de perfil)")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    @Operation(summary = "Listar usuários", description = "Requer ADMIN.")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<Page<UserResponseDTO>> findAll(Pageable pageable) {
        Page<UserResponseDTO> users = userService.findAll(pageable).map(userMapper::toResponseDTO);
        return ResponseEntity.ok(users);
    }

    @Operation(summary = "Buscar usuário por id", description = "Requer ser o próprio usuário ou ADMIN.")
    @PreAuthorize("hasRole('ADMIN') or #id == principal.id")
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(userMapper.toResponseDTO(userService.findById(id)));
    }

    @Operation(summary = "Criar usuário", description = "Criação administrativa de contas. Requer ADMIN "
            + "- para auto-cadastro use POST /api/auth/register.")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<UserResponseDTO> create(@Valid @RequestBody UserRequestDTO request) {
        User created = userService.create(userMapper.toEntity(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(userMapper.toResponseDTO(created));
    }

    @Operation(summary = "Atualizar perfil (nome/email)", description = "Requer ser o próprio usuário ou ADMIN. "
            + "Não altera a senha - use PUT /api/users/{id}/password.")
    @PreAuthorize("hasRole('ADMIN') or #id == principal.id")
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> update(@PathVariable Long id,
            @Valid @RequestBody UserUpdateRequestDTO request) {
        User updated = userService.updateProfile(id, request.firstName(), request.lastName(), request.email());
        return ResponseEntity.ok(userMapper.toResponseDTO(updated));
    }

    @Operation(summary = "Alterar senha", description = "Requer ser o próprio usuário ou ADMIN e informar a senha "
            + "atual correta.")
    @PreAuthorize("hasRole('ADMIN') or #id == principal.id")
    @PutMapping("/{id}/password")
    public ResponseEntity<Void> updatePassword(@PathVariable Long id,
            @Valid @RequestBody PasswordUpdateRequestDTO request) {
        userService.updatePassword(id, request.currentPassword(), request.newPassword());
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Excluir usuário", description = "Requer ADMIN.")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
