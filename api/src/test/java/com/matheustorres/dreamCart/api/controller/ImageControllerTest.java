package com.matheustorres.dreamCart.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.matheustorres.dreamCart.api.dto.response.ImageResponseDTO;
import com.matheustorres.dreamCart.api.mapper.ImageMapper;
import com.matheustorres.dreamCart.domain.exception.ResourceNotFoundException;
import com.matheustorres.dreamCart.domain.model.Image;
import com.matheustorres.dreamCart.domain.service.ImageService;

@WebMvcTest(ImageController.class)
@AutoConfigureMockMvc(addFilters = false)
@WithMockUser(roles = "ADMIN")
class ImageControllerTest extends AbstractControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ImageService imageService;

    @MockitoBean
    private ImageMapper imageMapper;

    private static final MockMultipartFile FILE = new MockMultipartFile("file", "photo.png", "image/png",
            "conteudo".getBytes());

    @Test
    void createReturnsCreatedImage() throws Exception {
        Image created = new Image();
        created.setId(1L);
        ImageResponseDTO responseDTO = ImageResponseDTO.builder()
                .id(1L)
                .fileName("photo.png")
                .fileType("image/png")
                .downloadUrl("/api/images/1/download")
                .build();

        given(imageService.create(any(), eq(1L))).willReturn(created);
        given(imageMapper.toResponseDTO(created)).willReturn(responseDTO);

        mockMvc.perform(multipart("/api/images").file(FILE).param("productId", "1"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.fileName").value("photo.png"))
                .andExpect(jsonPath("$.downloadUrl").value("/api/images/1/download"));
    }

    @Test
    void createReturnsBadRequestWhenProductIdMissing() throws Exception {
        mockMvc.perform(multipart("/api/images").file(FILE))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateReturnsUpdatedImage() throws Exception {
        Image updated = new Image();
        updated.setId(1L);
        ImageResponseDTO responseDTO = ImageResponseDTO.builder()
                .id(1L)
                .fileName("photo.png")
                .fileType("image/png")
                .downloadUrl("/api/images/1/download")
                .build();

        given(imageService.update(eq(1L), any(), eq(1L))).willReturn(updated);
        given(imageMapper.toResponseDTO(updated)).willReturn(responseDTO);

        mockMvc.perform(multipart(HttpMethod.PUT, "/api/images/{id}", 1L).file(FILE).param("productId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileName").value("photo.png"));
    }

    @Test
    void downloadReturnsNotFoundWhenMissing() throws Exception {
        given(imageService.findById(99L))
                .willThrow(new ResourceNotFoundException("Imagem não encontrada com id: 99"));

        mockMvc.perform(get("/api/images/{id}/download", 99L))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/images/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(imageService).delete(1L);
    }

    @Test
    void downloadReturnsFileBytes() throws Exception {
        Image image = new Image();
        image.setId(1L);
        image.setFileName("photo.png");
        image.setFileType("image/png");
        byte[] content = "conteudo".getBytes();

        given(imageService.findById(1L)).willReturn(image);
        given(imageService.readContent(image)).willReturn(content);

        mockMvc.perform(get("/api/images/{id}/download", 1L))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "image/png"))
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"photo.png\""));
    }
}
