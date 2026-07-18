package com.matheustorres.dreamCart.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.matheustorres.dreamCart.domain.model.Cart;

public interface CartRepository extends JpaRepository<Cart, Long> {
}
