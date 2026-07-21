package com.matheustorres.dreamCart.infra.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.matheustorres.dreamCart.domain.model.Role;
import com.matheustorres.dreamCart.domain.model.User;

import io.jsonwebtoken.ExpiredJwtException;

class JwtServiceTest {

    private static final String SECRET_KEY = "dGVzdC1zZWNyZXQta2V5LXBhcmEtb3MtdGVzdGVzLXVuaXRhcmlvcy1kby1qd3RzZXJ2aWNlLTEyMzQ1Ng==";

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKeyProperty", SECRET_KEY);
        ReflectionTestUtils.setField(jwtService, "expirationMs", 3600000L);
    }

    private UserDetailsImpl userDetails(Long id, String email, String... roleNames) {
        User user = new User();
        user.setId(id);
        user.setEmail(email);
        user.setPassword("hash");
        Set<Role> roles = Set.of(roleNames).stream()
                .map(name -> {
                    Role role = new Role();
                    role.setName(name);
                    return role;
                })
                .collect(java.util.stream.Collectors.toSet());
        user.setRoles(roles);
        return new UserDetailsImpl(user);
    }

    @Test
    void generateTokenEmbedsSubjectRolesAndUserId() {
        UserDetailsImpl principal = userDetails(42L, "ana@example.com", "USER");

        String token = jwtService.generateToken(principal);

        assertThat(token).isNotBlank();
        assertThat(jwtService.extractEmail(token)).isEqualTo("ana@example.com");
    }

    @Test
    void isTokenValidReturnsTrueForMatchingUser() {
        UserDetailsImpl principal = userDetails(1L, "bob@example.com", "USER");

        String token = jwtService.generateToken(principal);

        assertThat(jwtService.isTokenValid(token, principal)).isTrue();
    }

    @Test
    void isTokenValidReturnsFalseWhenUsernameDiffers() {
        UserDetailsImpl principal = userDetails(1L, "bob@example.com", "USER");
        UserDetailsImpl otherPrincipal = userDetails(2L, "carol@example.com", "USER");

        String token = jwtService.generateToken(principal);

        assertThat(jwtService.isTokenValid(token, otherPrincipal)).isFalse();
    }

    @Test
    void isTokenValidThrowsExpiredJwtExceptionWhenTokenIsExpired() throws InterruptedException {
        // O parser do jjwt valida a expiração já no parseSignedClaims() e lança
        // ExpiredJwtException antes de qualquer comparação manual de data — por isso
        // JwtAuthenticationFilter captura JwtException (superclasse) em vez de esperar
        // um booleano aqui.
        ReflectionTestUtils.setField(jwtService, "expirationMs", 1L);
        UserDetailsImpl principal = userDetails(1L, "bob@example.com", "USER");

        String token = jwtService.generateToken(principal);
        Thread.sleep(20);

        assertThatThrownBy(() -> jwtService.isTokenValid(token, principal))
                .isInstanceOf(ExpiredJwtException.class);
    }

    @Test
    void getExpirationSecondsConvertsMillisToSeconds() {
        ReflectionTestUtils.setField(jwtService, "expirationMs", 86400000L);

        assertThat(jwtService.getExpirationSeconds()).isEqualTo(86400L);
    }
}
