package com.matheustorres.dreamCart.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.matheustorres.dreamCart.domain.exception.ResourceNotFoundException;
import com.matheustorres.dreamCart.domain.model.Cart;
import com.matheustorres.dreamCart.domain.model.CartItem;
import com.matheustorres.dreamCart.domain.model.Product;
import com.matheustorres.dreamCart.domain.model.User;
import com.matheustorres.dreamCart.domain.repository.CartItemRepository;

@ExtendWith(MockitoExtension.class)
class CartItemServiceTest {

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private CartService cartService;

    @Mock
    private ProductService productService;

    @InjectMocks
    private CartItemService cartItemService;

    @Test
    void findAllReturnsPageFromRepository() {
        CartItem item = new CartItem();
        Pageable pageable = PageRequest.of(0, 10);
        when(cartItemRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(item)));

        Page<CartItem> result = cartItemService.findAll(pageable);

        assertThat(result.getContent()).containsExactly(item);
    }

    @Test
    void findByIdReturnsCartItemWhenFound() {
        CartItem item = new CartItem();
        when(cartItemRepository.findById(1L)).thenReturn(Optional.of(item));

        CartItem result = cartItemService.findById(1L);

        assertThat(result).isEqualTo(item);
    }

    @Test
    void findByIdThrowsWhenNotFound() {
        when(cartItemRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cartItemService.findById(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void isOwnerReturnsTrueWhenCartItemBelongsToUser() {
        User user = new User();
        user.setId(5L);
        Cart cart = new Cart();
        cart.setUser(user);
        CartItem item = new CartItem();
        item.setCart(cart);
        when(cartItemRepository.findById(1L)).thenReturn(Optional.of(item));

        assertThat(cartItemService.isOwner(1L, 5L)).isTrue();
    }

    @Test
    void isOwnerReturnsFalseWhenCartItemBelongsToAnotherUser() {
        User user = new User();
        user.setId(5L);
        Cart cart = new Cart();
        cart.setUser(user);
        CartItem item = new CartItem();
        item.setCart(cart);
        when(cartItemRepository.findById(1L)).thenReturn(Optional.of(item));

        assertThat(cartItemService.isOwner(1L, 99L)).isFalse();
    }

    @Test
    void createResolvesCartAndProductAddsItemAndRecalculatesTotal() {
        Cart cart = new Cart();
        Product product = new Product();
        product.setPrice(BigDecimal.valueOf(100));
        CartItem item = new CartItem();
        item.setQuantity(2);

        when(cartService.findById(1L)).thenReturn(cart);
        when(productService.findById(2L)).thenReturn(product);
        when(cartItemRepository.save(item)).thenReturn(item);
        when(cartService.save(cart)).thenReturn(cart);

        CartItem result = cartItemService.create(item, 1L, 2L);

        assertThat(result.getProduct()).isEqualTo(product);
        assertThat(result.getUnitPrice()).isEqualByComparingTo(BigDecimal.valueOf(100));
        assertThat(result.getTotalPrice()).isEqualByComparingTo(BigDecimal.valueOf(200));
        assertThat(cart.getItems()).contains(item);
        assertThat(cart.getTotalAmount()).isEqualByComparingTo(BigDecimal.valueOf(200));
        verify(cartService).save(cart);
    }

    @Test
    void updateChangesQuantityAndRecalculatesCartTotal() {
        Cart cart = new Cart();
        CartItem existing = new CartItem();
        existing.setUnitPrice(BigDecimal.valueOf(50));
        existing.setQuantity(1);
        cart.addItem(existing);

        when(cartItemRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(cartService.save(cart)).thenReturn(cart);

        CartItem result = cartItemService.update(10L, 4);

        assertThat(result.getQuantity()).isEqualTo(4);
        assertThat(result.getTotalPrice()).isEqualByComparingTo(BigDecimal.valueOf(200));
        assertThat(cart.getTotalAmount()).isEqualByComparingTo(BigDecimal.valueOf(200));
        verify(cartService).save(cart);
    }

    @Test
    void deleteRemovesItemFromCartAndRecalculatesTotal() {
        Cart cart = new Cart();
        CartItem existing = new CartItem();
        existing.setUnitPrice(BigDecimal.TEN);
        existing.setQuantity(2);
        cart.addItem(existing);

        when(cartItemRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(cartService.save(cart)).thenReturn(cart);

        cartItemService.delete(5L);

        assertThat(cart.getItems()).doesNotContain(existing);
        assertThat(cart.getTotalAmount()).isEqualByComparingTo(BigDecimal.ZERO);
        verify(cartService).save(cart);
    }
}
