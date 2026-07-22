package com.matheustorres.dreamCart.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import com.matheustorres.dreamCart.domain.model.User;
import com.matheustorres.dreamCart.domain.repository.CartRepository;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private CartService cartService;

    @Test
    void findAllReturnsPageFromRepository() {
        Cart cart = new Cart();
        Pageable pageable = PageRequest.of(0, 10);
        when(cartRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(cart)));

        Page<Cart> result = cartService.findAll(pageable);

        assertThat(result.getContent()).containsExactly(cart);
    }

    @Test
    void findByIdReturnsCartWhenFound() {
        Cart cart = new Cart();
        when(cartRepository.findById(1L)).thenReturn(Optional.of(cart));

        Cart result = cartService.findById(1L);

        assertThat(result).isEqualTo(cart);
    }

    @Test
    void findByIdThrowsWhenNotFound() {
        when(cartRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cartService.findById(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void findByUserIdReturnsCartWhenFound() {
        Cart cart = new Cart();
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));

        Cart result = cartService.findByUserId(1L);

        assertThat(result).isEqualTo(cart);
    }

    @Test
    void findByUserIdThrowsWhenNotFound() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cartService.findByUserId(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void isOwnerReturnsTrueWhenCartBelongsToUser() {
        User user = new User();
        user.setId(5L);
        Cart cart = new Cart();
        cart.setUser(user);
        when(cartRepository.findById(1L)).thenReturn(Optional.of(cart));

        assertThat(cartService.isOwner(1L, 5L)).isTrue();
    }

    @Test
    void isOwnerReturnsFalseWhenCartBelongsToAnotherUser() {
        User user = new User();
        user.setId(5L);
        Cart cart = new Cart();
        cart.setUser(user);
        when(cartRepository.findById(1L)).thenReturn(Optional.of(cart));

        assertThat(cartService.isOwner(1L, 99L)).isFalse();
    }

    @Test
    void createResolvesUserAndSavesCart() {
        User user = new User();
        user.setId(5L);
        Cart cart = new Cart();
        when(userService.findById(5L)).thenReturn(user);
        when(cartRepository.save(cart)).thenReturn(cart);

        Cart result = cartService.create(cart, 5L);

        assertThat(result.getUser()).isEqualTo(user);
        verify(cartRepository).save(cart);
    }

    @Test
    void saveDelegatesToRepository() {
        Cart cart = new Cart();
        when(cartRepository.save(cart)).thenReturn(cart);

        Cart result = cartService.save(cart);

        assertThat(result).isEqualTo(cart);
    }

    @Test
    void deleteRemovesExistingCart() {
        Cart existing = new Cart();
        when(cartRepository.findById(1L)).thenReturn(Optional.of(existing));

        cartService.delete(1L);

        verify(cartRepository).delete(existing);
    }
}
