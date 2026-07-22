package com.matheustorres.dreamCart.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.matheustorres.dreamCart.api.dto.response.UserResponseDTO;
import com.matheustorres.dreamCart.api.mapper.UserMapper;
import com.matheustorres.dreamCart.domain.exception.InvalidCredentialsException;
import com.matheustorres.dreamCart.domain.model.User;
import com.matheustorres.dreamCart.domain.service.AuthService;
import com.matheustorres.dreamCart.domain.service.UserService;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc
class AuthControllerTest extends AbstractControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private UserMapper userMapper;

    @MockitoBean
    private AuthService authService;

    @Test
    void registerReturnsCreatedUser() throws Exception {
        User created = new User();
        created.setId(1L);
        UserResponseDTO responseDTO = UserResponseDTO.builder()
                .id(1L)
                .firstName("Ana")
                .lastName("Silva")
                .email("ana@example.com")
                .build();

        given(userMapper.toEntity(any())).willReturn(new User());
        given(userService.create(any())).willReturn(created);
        given(userMapper.toResponseDTO(created)).willReturn(responseDTO);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"Ana","lastName":"Silva","email":"ana@example.com","password":"secret123"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("ana@example.com"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void registerReturnsConflictWhenEmailAlreadyExists() throws Exception {
        given(userMapper.toEntity(any())).willReturn(new User());
        given(userService.create(any())).willThrow(new DataIntegrityViolationException("duplicate entry"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"Ana","lastName":"Silva","email":"ana@example.com","password":"secret123"}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void registerReturnsBadRequestWhenEmailIsBlank() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"Ana","lastName":"Silva","email":"","password":"secret123"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void loginReturnsTokenWhenCredentialsAreValid() throws Exception {
        given(authService.login("ana@example.com", "secret123")).willReturn("jwt-token-fake");
        given(jwtService.getExpirationSeconds()).willReturn(86400L);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"ana@example.com","password":"secret123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token-fake"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(86400));
    }

    @Test
    void loginReturnsUnauthorizedWhenCredentialsAreInvalid() throws Exception {
        given(authService.login("ana@example.com", "wrong"))
                .willThrow(new InvalidCredentialsException("Email ou senha inválidos"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"ana@example.com","password":"wrong"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Email ou senha inválidos"));
    }

    @Test
    void loginReturnsBadRequestWhenEmailIsInvalid() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"not-an-email","password":"secret123"}
                                """))
                .andExpect(status().isBadRequest());
    }
}
