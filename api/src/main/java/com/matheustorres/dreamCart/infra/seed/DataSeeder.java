package com.matheustorres.dreamCart.infra.seed;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import javax.imageio.ImageIO;

import org.hibernate.engine.jdbc.proxy.BlobProxy;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.matheustorres.dreamCart.domain.model.Category;
import com.matheustorres.dreamCart.domain.model.Image;
import com.matheustorres.dreamCart.domain.model.Product;
import com.matheustorres.dreamCart.domain.model.Role;
import com.matheustorres.dreamCart.domain.model.User;
import com.matheustorres.dreamCart.domain.repository.CategoryRepository;
import com.matheustorres.dreamCart.domain.repository.ImageRepository;
import com.matheustorres.dreamCart.domain.repository.ProductRepository;
import com.matheustorres.dreamCart.domain.repository.RoleRepository;
import com.matheustorres.dreamCart.domain.repository.UserRepository;

import lombok.RequiredArgsConstructor;

/**
 * Popula o banco com categorias, produtos, imagens e usuários de teste em ambientes vazios (dev/local).
 * Não faz nada se já existir alguma categoria - idempotente entre restarts.
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private static final Color[] PALETTE = {
            new Color(0xE0, 0x7A, 0x1F), new Color(0x2E, 0x6F, 0x95), new Color(0x4A, 0x8B, 0x5A),
            new Color(0x9A, 0x4B, 0x8C), new Color(0xC2, 0x4A, 0x4A), new Color(0x6B, 0x5B, 0x95),
            new Color(0x3E, 0x7C, 0x6B), new Color(0xA6, 0x7A, 0x2E),
    };

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final ImageRepository imageRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (categoryRepository.count() > 0) {
            return;
        }

        Category electronics = categoryRepository.save(newCategory("Eletrônicos"));
        Category home = categoryRepository.save(newCategory("Casa"));
        Category fashion = categoryRepository.save(newCategory("Moda"));
        Category sports = categoryRepository.save(newCategory("Esporte"));

        List<Product> products = productRepository.saveAll(List.of(
                newProduct("Notebook Gamer Pro", "Dell", "4899.90", 12, electronics,
                        "Notebook gamer 32GB RAM, RTX, tela 165Hz."),
                newProduct("Fone Bluetooth ANC", "Sony", "899.00", 40, electronics,
                        "Cancelamento de ruído ativo, 30h de bateria."),
                newProduct("Smartwatch Series X", "Apple", "2499.00", 3, electronics,
                        "GPS, monitor cardíaco, resistente à água."),
                newProduct("Cadeira Ergonômica", "Herman Miller", "3299.00", 8, home,
                        "Suporte lombar ajustável, malha respirável."),
                newProduct("Luminária de Mesa LED", "Xiaomi", "179.90", 60, home,
                        "Três temperaturas de luz, toque regulável."),
                newProduct("Jaqueta Corta-Vento", "The North Face", "549.00", 25, fashion,
                        "Impermeável, leve, dobrável para viagem."),
                newProduct("Tênis Performance", "Nike", "699.00", 2, fashion,
                        "Amortecimento responsivo para corrida."),
                newProduct("Bicicleta Speed Carbon", "Caloi", "8999.00", 5, sports,
                        "Quadro em carbono, 22 marchas.")));

        for (int i = 0; i < products.size(); i++) {
            imageRepository.save(newPlaceholderImage(products.get(i), PALETTE[i % PALETTE.length]));
        }

        Role adminRole = roleRepository.findByName("ADMIN")
                .orElseThrow(() -> new IllegalStateException("Role ADMIN não encontrada - rode as migrations."));
        Role userRole = roleRepository.findByName("USER")
                .orElseThrow(() -> new IllegalStateException("Role USER não encontrada - rode as migrations."));

        userRepository.save(newUser("Admin", "dreamCart", "admin@dreamcart.com", "admin123", Set.of(adminRole)));
        userRepository.save(newUser("Cliente", "Teste", "cliente@dreamcart.com", "cliente123", Set.of(userRole)));
    }

    private Category newCategory(String name) {
        Category category = new Category();
        category.setName(name);
        return category;
    }

    private Product newProduct(String name, String brand, String price, int inventory, Category category,
            String description) {
        Product product = new Product();
        product.setName(name);
        product.setBrand(brand);
        product.setPrice(new BigDecimal(price));
        product.setInventory(inventory);
        product.setDescription(description);
        product.setCategory(category);
        return product;
    }

    private User newUser(String firstName, String lastName, String email, String rawPassword, Set<Role> roles) {
        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRoles(roles);
        return user;
    }

    private Image newPlaceholderImage(Product product, Color color) {
        Image image = new Image();
        image.setProduct(product);
        image.setFileName("produto-" + product.getId() + ".png");
        image.setFileType("image/png");
        image.setImage(BlobProxy.generateProxy(generatePlaceholderPng(product.getName(), color)));
        return image;
    }

    private byte[] generatePlaceholderPng(String label, Color color) {
        int size = 600;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(color);
        g.fillRect(0, 0, size, size);

        String initials = initialsOf(label);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 220));
        var metrics = g.getFontMetrics();
        int x = (size - metrics.stringWidth(initials)) / 2;
        int y = (size - metrics.getHeight()) / 2 + metrics.getAscent();
        g.drawString(initials, x, y);
        g.dispose();

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            ImageIO.write(img, "png", out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Falha ao gerar imagem de teste", e);
        }
    }

    private String initialsOf(String label) {
        String[] words = label.trim().split("\\s+");
        StringBuilder initials = new StringBuilder();
        for (String word : words) {
            if (!word.isEmpty() && initials.length() < 2) {
                initials.append(Character.toUpperCase(word.charAt(0)));
            }
        }
        return initials.toString();
    }
}
