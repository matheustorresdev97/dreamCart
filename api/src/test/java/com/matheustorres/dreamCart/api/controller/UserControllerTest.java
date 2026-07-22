package com.matheustorres.dreamCart.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.matheustorres.dreamCart.api.config.WebConfig;
import com.matheustorres.dreamCart.api.dto.response.UserResponseDTO;
import com.matheustorres.dreamCart.api.mapper.UserMapper;
import com.matheustorres.dreamCart.domain.exception.ResourceNotFoundException;
import com.matheustorres.dreamCart.domain.model.User;
import com.matheustorres.dreamCart.domain.service.UserService;
import com.matheustorres.dreamCart.infra.security.WithMockAppUser;

@WebMvcTest(UserController.class)
@Import(WebConfig.class)
@AutoConfigureMockMvc
@WithMockUser(roles = "ADMIN")
class UserControllerTest extends AbstractControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private UserMapper userMapper;

    private static final String REQUEST_JSON = """
            {"firstName":"Ana","lastName":"Silva","email":"ana@example.com","password":"secret123"}
            """;

    private static final String UPDATE_REQUEST_JSON = """
            {"firstName":"Ana","lastName":"Silva","email":"ana@example.com"}
            """;

    private static final String PASSWORD_REQUEST_JSON = """
            {"currentPassword":"secret123","newPassword":"newSecret456"}
            """;

    private UserResponseDTO responseDTO() {
        return UserResponseDTO.builder()
                .id(1L)
                .firstName("Ana")
                .lastName("Silva")
                .email("ana@example.com")
                .build();
    }

    @Test
    void findAllReturnsPageOfUsers() throws Exception {
        User user = new User();
        UserResponseDTO responseDTO = responseDTO();

        given(userService.findAll(any())).willReturn(new PageImpl<>(List.of(user)));
        given(userMapper.toResponseDTO(user)).willReturn(responseDTO);

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].email").value("ana@example.com"));
    }

    @Test
    void findByIdAsAdminReturnsUser() throws Exception {
        User user = new User();
        UserResponseDTO responseDTO = responseDTO();

        given(userService.findById(1L)).willReturn(user);
        given(userMapper.toResponseDTO(user)).willReturn(responseDTO);

        mockMvc.perform(get("/api/users/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @WithMockAppUser(id = 1L, roles = "USER")
    void findByIdAsOwnerReturnsUser() throws Exception {
        User user = new User();
        UserResponseDTO responseDTO = responseDTO();

        given(userService.findById(1L)).willReturn(user);
        given(userMapper.toResponseDTO(user)).willReturn(responseDTO);

        mockMvc.perform(get("/api/users/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @WithMockAppUser(id = 2L, roles = "USER")
    void findByIdAsNonOwnerReturnsForbidden() throws Exception {
        mockMvc.perform(get("/api/users/{id}", 1L))
                .andExpect(status().isForbidden());
    }

    @Test
    void findByIdReturnsNotFoundWhenMissing() throws Exception {
        given(userService.findById(99L))
                .willThrow(new ResourceNotFoundException("Usuário não encontrado com id: 99"));

        mockMvc.perform(get("/api/users/{id}", 99L))
                .andExpect(status().isNotFound());
    }

    @Test
    void createReturnsCreatedUser() throws Exception {
        User created = new User();
        created.setId(1L);
        UserResponseDTO responseDTO = responseDTO();

        given(userMapper.toEntity(any())).willReturn(new User());
        given(userService.create(any())).willReturn(created);
        given(userMapper.toResponseDTO(created)).willReturn(responseDTO);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("ana@example.com"));
    }

    @Test
    void createReturnsBadRequestWhenEmailIsBlank() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"Ana","lastName":"Silva","email":"","password":"secret123"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockAppUser(id = 1L, roles = "USER")
    void createAsNonAdminReturnsForbidden() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REQUEST_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void updateAsAdminReturnsUpdatedUser() throws Exception {
        User updated = new User();
        updated.setId(1L);
        UserResponseDTO responseDTO = responseDTO();

        given(userService.updateProfile(1L, "Ana", "Silva", "ana@example.com")).willReturn(updated);
        given(userMapper.toResponseDTO(updated)).willReturn(responseDTO);

        mockMvc.perform(put("/api/users/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(UPDATE_REQUEST_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ana@example.com"));
    }

    @Test
    @WithMockAppUser(id = 2L, roles = "USER")
    void updateAsNonOwnerReturnsForbidden() throws Exception {
        mockMvc.perform(put("/api/users/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(UPDATE_REQUEST_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockAppUser(id = 1L, roles = "USER")
    void updatePasswordAsOwnerReturnsNoContent() throws Exception {
        mockMvc.perform(put("/api/users/{id}/password", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(PASSWORD_REQUEST_JSON))
                .andExpect(status().isNoContent());

        verify(userService).updatePassword(1L, "secret123", "newSecret456");
    }

    @Test
    @WithMockAppUser(id = 2L, roles = "USER")
    void updatePasswordAsNonOwnerReturnsForbidden() throws Exception {
        mockMvc.perform(put("/api/users/{id}/password", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(PASSWORD_REQUEST_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/users/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(userService).delete(1L);
    }
}
