package com.matheustorres.dreamCart.api.controller;

import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.matheustorres.dreamCart.infra.security.CustomUserDetailsService;
import com.matheustorres.dreamCart.infra.security.JwtService;

/**
 * SecurityConfig é sempre carregado pelo @WebMvcTest (ele não filtra @Configuration),
 * e exige JwtAuthenticationFilter -> JwtService/CustomUserDetailsService, que são
 * @Service e ficam fora da fatia de teste. Mockar os dois aqui resolve o contexto para
 * qualquer teste de controller sem precisar simular nada (nenhum teste envia header
 * Authorization, então JwtAuthenticationFilter nunca usa esses mocks de verdade).
 */
public abstract class AbstractControllerTest {

    @MockitoBean
    protected JwtService jwtService;

    @MockitoBean
    protected CustomUserDetailsService customUserDetailsService;
}
