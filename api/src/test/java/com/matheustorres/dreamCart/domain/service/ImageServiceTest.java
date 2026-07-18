package com.matheustorres.dreamCart.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.hibernate.engine.jdbc.proxy.BlobProxy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import com.matheustorres.dreamCart.domain.exception.ResourceNotFoundException;
import com.matheustorres.dreamCart.domain.model.Image;
import com.matheustorres.dreamCart.domain.model.Product;
import com.matheustorres.dreamCart.domain.repository.ImageRepository;

@ExtendWith(MockitoExtension.class)
class ImageServiceTest {

    @Mock
    private ImageRepository imageRepository;

    @Mock
    private ProductService productService;

    @InjectMocks
    private ImageService imageService;

    @Test
    void findByIdReturnsImageWhenFound() {
        Image image = new Image();
        image.setId(1L);
        when(imageRepository.findById(1L)).thenReturn(Optional.of(image));

        Image result = imageService.findById(1L);

        assertThat(result).isEqualTo(image);
    }

    @Test
    void findByIdThrowsWhenNotFound() {
        when(imageRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> imageService.findById(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void createResolvesProductAndStoresFileMetadata() {
        Product product = new Product();
        product.setId(5L);
        MockMultipartFile file = new MockMultipartFile("file", "photo.png", "image/png", "conteudo".getBytes());
        when(productService.findById(5L)).thenReturn(product);
        when(imageRepository.save(any(Image.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Image result = imageService.create(file, 5L);

        assertThat(result.getFileName()).isEqualTo("photo.png");
        assertThat(result.getFileType()).isEqualTo("image/png");
        assertThat(result.getProduct()).isEqualTo(product);
        assertThat(result.getImage()).isNotNull();
    }

    @Test
    void updateReplacesFileAndProduct() {
        Image existing = new Image();
        existing.setId(1L);
        existing.setFileName("antigo.png");

        Product product = new Product();
        product.setId(7L);
        MockMultipartFile file = new MockMultipartFile("file", "novo.png", "image/png", "novo-conteudo".getBytes());

        when(imageRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(productService.findById(7L)).thenReturn(product);
        when(imageRepository.save(existing)).thenReturn(existing);

        Image result = imageService.update(1L, file, 7L);

        assertThat(result.getFileName()).isEqualTo("novo.png");
        assertThat(result.getFileType()).isEqualTo("image/png");
        assertThat(result.getProduct()).isEqualTo(product);
    }

    @Test
    void deleteRemovesExistingImage() {
        Image existing = new Image();
        existing.setId(1L);
        when(imageRepository.findById(1L)).thenReturn(Optional.of(existing));

        imageService.delete(1L);

        verify(imageRepository).delete(existing);
    }

    @Test
    void readContentReturnsStoredBytes() {
        byte[] bytes = "conteudo".getBytes();
        Image image = new Image();
        image.setImage(BlobProxy.generateProxy(bytes));

        byte[] result = imageService.readContent(image);

        assertThat(result).isEqualTo(bytes);
    }
}
