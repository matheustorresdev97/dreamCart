package com.matheustorres.dreamCart.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.matheustorres.dreamCart.domain.model.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}
