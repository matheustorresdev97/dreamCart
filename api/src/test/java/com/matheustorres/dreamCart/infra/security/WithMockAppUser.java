package com.matheustorres.dreamCart.infra.security;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.security.test.context.support.WithSecurityContext;

/**
 * Simula um Authentication cujo principal é um UserDetailsImpl de verdade (não o
 * User genérico do @WithMockUser), necessário porque as regras @PreAuthorize do
 * projeto usam "principal.id" no SpEL.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.METHOD, ElementType.TYPE })
@WithSecurityContext(factory = WithMockAppUserSecurityContextFactory.class)
public @interface WithMockAppUser {

    long id() default 1L;

    String email() default "user@example.com";

    String[] roles() default { "USER" };
}
