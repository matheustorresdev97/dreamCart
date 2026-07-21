package com.matheustorres.dreamCart.domain.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.matheustorres.dreamCart.domain.exception.ResourceNotFoundException;
import com.matheustorres.dreamCart.domain.model.Cart;
import com.matheustorres.dreamCart.domain.model.CartItem;
import com.matheustorres.dreamCart.domain.model.Product;
import com.matheustorres.dreamCart.domain.repository.CartItemRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CartItemService {

    private final CartItemRepository cartItemRepository;
    private final CartService cartService;
    private final ProductService productService;

    public Page<CartItem> findAll(Pageable pageable) {
        return cartItemRepository.findAll(pageable);
    }

    public CartItem findById(Long id) {
        return cartItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item do carrinho não encontrado com id: " + id));
    }

    public boolean isOwner(Long cartItemId, Long userId) {
        return findById(cartItemId).getCart().getUser().getId().equals(userId);
    }

    public CartItem create(CartItem item, Long cartId, Long productId) {
        Cart cart = cartService.findById(cartId);
        Product product = productService.findById(productId);
        item.setProduct(product);
        item.setUnitPrice(product.getPrice());
        item.setCart(cart);
        CartItem saved = cartItemRepository.save(item);
        cart.addItem(saved);
        cartService.save(cart);
        return saved;
    }

    public CartItem update(Long id, int quantity) {
        CartItem existing = findById(id);
        existing.setQuantity(quantity);
        existing.getCart().updateTotalAmount();
        cartService.save(existing.getCart());
        return existing;
    }

    public void delete(Long id) {
        CartItem existing = findById(id);
        Cart cart = existing.getCart();
        cart.removeItem(existing);
        cartService.save(cart);
    }
}
