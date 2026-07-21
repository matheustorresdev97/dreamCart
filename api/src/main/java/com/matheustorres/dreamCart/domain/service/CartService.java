package com.matheustorres.dreamCart.domain.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.matheustorres.dreamCart.domain.exception.ResourceNotFoundException;
import com.matheustorres.dreamCart.domain.model.Cart;
import com.matheustorres.dreamCart.domain.repository.CartRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final UserService userService;

    public Page<Cart> findAll(Pageable pageable) {
        return cartRepository.findAll(pageable);
    }

    public Cart findById(Long id) {
        return cartRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Carrinho não encontrado com id: " + id));
    }

    public Cart findByUserId(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Carrinho não encontrado para o usuário: " + userId));
    }

    public boolean isOwner(Long cartId, Long userId) {
        return findById(cartId).getUser().getId().equals(userId);
    }

    public Cart create(Cart cart, Long userId) {
        cart.setUser(userService.findById(userId));
        return cartRepository.save(cart);
    }

    public Cart save(Cart cart) {
        return cartRepository.save(cart);
    }

    public void delete(Long id) {
        Cart existing = findById(id);
        cartRepository.delete(existing);
    }
}
