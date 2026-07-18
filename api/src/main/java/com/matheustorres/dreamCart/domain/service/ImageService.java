package com.matheustorres.dreamCart.domain.service;

import java.io.IOException;
import java.sql.SQLException;

import org.hibernate.engine.jdbc.proxy.BlobProxy;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.matheustorres.dreamCart.domain.exception.ResourceNotFoundException;
import com.matheustorres.dreamCart.domain.model.Image;
import com.matheustorres.dreamCart.domain.repository.ImageRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ImageService {

    private final ImageRepository imageRepository;
    private final ProductService productService;

    public Image findById(Long id) {
        return imageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Imagem não encontrada com id: " + id));
    }

    public Image create(MultipartFile file, Long productId) {
        Image image = new Image();
        image.setProduct(productService.findById(productId));
        applyFile(image, file);
        return imageRepository.save(image);
    }

    public Image update(Long id, MultipartFile file, Long productId) {
        Image existing = findById(id);
        existing.setProduct(productService.findById(productId));
        applyFile(existing, file);
        return imageRepository.save(existing);
    }

    public void delete(Long id) {
        Image existing = findById(id);
        imageRepository.delete(existing);
    }

    public byte[] readContent(Image image) {
        try {
            return image.getImage().getBinaryStream().readAllBytes();
        } catch (SQLException | IOException e) {
            throw new IllegalStateException("Falha ao ler o conteúdo da imagem", e);
        }
    }

    private void applyFile(Image image, MultipartFile file) {
        try {
            image.setFileName(file.getOriginalFilename());
            image.setFileType(file.getContentType());
            image.setImage(BlobProxy.generateProxy(file.getBytes()));
        } catch (IOException e) {
            throw new IllegalStateException("Falha ao ler o arquivo enviado", e);
        }
    }
}
