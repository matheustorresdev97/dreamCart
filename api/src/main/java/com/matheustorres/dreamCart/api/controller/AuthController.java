package com.matheustorres.dreamCart.api.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.matheustorres.dreamCart.api.dto.request.LoginRequestDTO;
import com.matheustorres.dreamCart.api.dto.request.UserRequestDTO;
import com.matheustorres.dreamCart.api.dto.response.AuthResponseDTO;
import com.matheustorres.dreamCart.api.dto.response.UserResponseDTO;
import com.matheustorres.dreamCart.api.mapper.UserMapper;
import com.matheustorres.dreamCart.domain.model.User;
import com.matheustorres.dreamCart.domain.service.AuthService;
import com.matheustorres.dreamCart.domain.service.UserService;
import com.matheustorres.dreamCart.infra.security.JwtService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Auth", description = "Registro e login (públicos, sem autenticação)")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final UserMapper userMapper;
    private final AuthService authService;
    private final JwtService jwtService;

    @Operation(summary = "Auto-cadastro", description = "Cria uma conta com role USER. Público.")
    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(@Valid @RequestBody UserRequestDTO request) {
        User created = userService.create(userMapper.toEntity(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(userMapper.toResponseDTO(created));
    }

    @Operation(summary = "Login", description = "Valida email/senha e devolve um JWT (Bearer). Público.")
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        String token = authService.login(request.email(), request.password());
        return ResponseEntity.ok(new AuthResponseDTO(token, "Bearer", jwtService.getExpirationSeconds()));
    }
}
