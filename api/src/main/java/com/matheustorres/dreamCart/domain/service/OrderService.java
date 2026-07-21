package com.matheustorres.dreamCart.domain.service;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.matheustorres.dreamCart.domain.enums.OrderStatus;
import com.matheustorres.dreamCart.domain.exception.ResourceNotFoundException;
import com.matheustorres.dreamCart.domain.model.Order;
import com.matheustorres.dreamCart.domain.repository.OrderRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserService userService;

    public Page<Order> findAll(Pageable pageable) {
        return orderRepository.findAll(pageable);
    }

    public Order findById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado com id: " + id));
    }

    public Page<Order> findByUserId(Long userId, Pageable pageable) {
        return orderRepository.findByUserId(userId, pageable);
    }

    public boolean isOwner(Long orderId, Long userId) {
        return findById(orderId).getUser().getId().equals(userId);
    }

    public Order create(Order order, Long userId) {
        order.setUser(userService.findById(userId));
        order.setOrderDate(LocalDate.now());
        order.setOrderStatus(OrderStatus.PENDING);
        order.setTotalAmount(BigDecimal.ZERO);
        return orderRepository.save(order);
    }

    public Order updateStatus(Long id, OrderStatus status) {
        Order existing = findById(id);
        existing.setOrderStatus(status);
        return orderRepository.save(existing);
    }

    public void delete(Long id) {
        Order existing = findById(id);
        orderRepository.delete(existing);
    }

    public Order recalculateTotal(Order order) {
        BigDecimal total = order.getOrderItems().stream()
                .map(item -> item.getPrice() == null ? BigDecimal.ZERO
                        : item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setTotalAmount(total);
        return orderRepository.save(order);
    }
}
