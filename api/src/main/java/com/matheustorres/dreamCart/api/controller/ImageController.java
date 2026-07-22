package com.matheustorres.dreamCart.api.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.matheustorres.dreamCart.api.dto.request.ImageRequestDTO;
import com.matheustorres.dreamCart.api.dto.response.ImageResponseDTO;
import com.matheustorres.dreamCart.api.mapper.ImageMapper;
import com.matheustorres.dreamCart.domain.model.Image;
import com.matheustorres.dreamCart.domain.service.ImageService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Images", description = "Upload/download de imagens de produto - escrita restrita a ADMIN")
@RestController
@RequestMapping("/api/images")
@RequiredArgsConstructor
public class ImageController {

    private final ImageService imageService;
    private final ImageMapper imageMapper;

    @Operation(summary = "Enviar imagem para um produto", description = "Requer ADMIN. multipart/form-data com "
            + "os campos 'productId' e 'file'.")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImageResponseDTO> create(@Valid @ModelAttribute ImageRequestDTO request,
            @RequestParam("file") MultipartFile file) {
        Image created = imageService.create(file, request.productId());
        return ResponseEntity.status(HttpStatus.CREATED).body(imageMapper.toResponseDTO(created));
    }

    @Operation(summary = "Substituir a imagem de um produto", description = "Requer ADMIN.")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping(path = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImageResponseDTO> update(@PathVariable Long id,
            @Valid @ModelAttribute ImageRequestDTO request, @RequestParam("file") MultipartFile file) {
        Image updated = imageService.update(id, file, request.productId());
        return ResponseEntity.ok(imageMapper.toResponseDTO(updated));
    }

    @Operation(summary = "Excluir imagem", description = "Requer ADMIN.")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        imageService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Baixar o arquivo da imagem", description = "Público, não requer autenticação.")
    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable Long id) {
        Image image = imageService.findById(id);
        byte[] content = imageService.readContent(image);
        MediaType mediaType = image.getFileType() != null
                ? MediaType.parseMediaType(image.getFileType())
                : MediaType.APPLICATION_OCTET_STREAM;

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + image.getFileName() + "\"")
                .body(content);
    }
}
