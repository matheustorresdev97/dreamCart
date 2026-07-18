package com.matheustorres.dreamCart.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.matheustorres.dreamCart.domain.model.CartItem;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
}
