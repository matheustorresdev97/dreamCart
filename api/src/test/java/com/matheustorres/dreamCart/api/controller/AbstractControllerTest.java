package com.matheustorres.dreamCart.api.controller;

import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.matheustorres.dreamCart.api.config.SecurityConfig;
import com.matheustorres.dreamCart.infra.security.CustomUserDetailsService;
import com.matheustorres.dreamCart.infra.security.JwtAccessDeniedHandler;
import com.matheustorres.dreamCart.infra.security.JwtAuthenticationEntryPoint;
import com.matheustorres.dreamCart.infra.security.JwtAuthenticationFilter;
import com.matheustorres.dreamCart.infra.security.JwtService;

/**
 * @WebMvcTest só escaneia @Controller/@ControllerAdvice — @Configuration (como o
 * SecurityConfig do projeto) NÃO é carregado automaticamente, então sem esse @Import
 * o Spring Boot substitui por uma SecurityFilterChain padrão sua e @EnableMethodSecurity
 * nunca é ativado: todo @PreAuthorize vira um no-op silencioso nos testes. Importamos o
 * SecurityConfig real para que hasRole(...)/isOwner(...) sejam de fato avaliados.
 * JwtService/CustomUserDetailsService são mockados só para satisfazer o construtor de
 * JwtAuthenticationFilter (nenhum teste envia header Authorization, então esses mocks
 * nunca são realmente exercitados).
 */
@Import({ SecurityConfig.class, JwtAuthenticationFilter.class, JwtAuthenticationEntryPoint.class,
        JwtAccessDeniedHandler.class })
public abstract class AbstractControllerTest {

    @MockitoBean
    protected JwtService jwtService;

    @MockitoBean
    protected CustomUserDetailsService customUserDetailsService;
}
