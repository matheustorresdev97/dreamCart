package com.matheustorres.dreamCart.domain.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

import com.matheustorres.dreamCart.domain.exception.InvalidCredentialsException;
import com.matheustorres.dreamCart.infra.security.JwtService;
import com.matheustorres.dreamCart.infra.security.UserDetailsImpl;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public String login(String email, String password) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, password));
            UserDetailsImpl principal = (UserDetailsImpl) authentication.getPrincipal();
            return jwtService.generateToken(principal);
        } catch (AuthenticationException ex) {
            throw new InvalidCredentialsException("Email ou senha inválidos");
        }
    }
}
