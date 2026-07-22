package com.matheustorres.dreamCart.infra.openapi;

import java.util.List;
import java.util.Set;

import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.method.HandlerMethod;

import com.matheustorres.dreamCart.api.controller.CategoryController;
import com.matheustorres.dreamCart.api.controller.ProductController;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.Operation;

@Configuration
@OpenAPIDefinition(info = @Info(title = "dreamCart API", version = "v1",
        description = "API de e-commerce (catálogo, carrinho, pedidos e checkout) com autenticação JWT. "
                + "Projeto de estudo de Spring Boot/Spring Security."),
        security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT",
        description = "Informe o token obtido em POST /api/auth/login (sem o prefixo \"Bearer \", o Swagger adiciona automaticamente)")
public class OpenApiConfig {

    private static final Set<Class<?>> PUBLIC_GET_CONTROLLERS = Set.of(ProductController.class,
            CategoryController.class);

    /**
     * Espelha a regra de SecurityConfig (GET de /api/products/** e /api/categories/** liberado
     * com permitAll) no Swagger, removendo o cadeado de "requer token" desses métodos GET no
     * documento OpenAPI - sem isso, ficariam marcados como protegidos por herdarem o
     * @SecurityRequirement global declarado em @OpenAPIDefinition.
     */
    @Bean
    public OperationCustomizer publicCatalogGetOperationCustomizer() {
        return (Operation operation, HandlerMethod handlerMethod) -> {
            boolean isPublicGet = PUBLIC_GET_CONTROLLERS.contains(handlerMethod.getBeanType())
                    && handlerMethod.getMethodAnnotation(GetMapping.class) != null;
            if (isPublicGet) {
                operation.setSecurity(List.of());
            }
            return operation;
        };
    }
}
