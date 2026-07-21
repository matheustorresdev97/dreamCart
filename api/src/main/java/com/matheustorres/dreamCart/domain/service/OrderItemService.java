package com.matheustorres.dreamCart.domain.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.matheustorres.dreamCart.domain.exception.ResourceNotFoundException;
import com.matheustorres.dreamCart.domain.model.Order;
import com.matheustorres.dreamCart.domain.model.OrderItem;
import com.matheustorres.dreamCart.domain.model.Product;
import com.matheustorres.dreamCart.domain.repository.OrderItemRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderItemService {

    private final OrderItemRepository orderItemRepository;
    private final OrderService orderService;
    private final ProductService productService;

    public Page<OrderItem> findAll(Pageable pageable) {
        return orderItemRepository.findAll(pageable);
    }

    public OrderItem findById(Long id) {
        return orderItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item do pedido não encontrado com id: " + id));
    }

    public boolean isOwner(Long orderItemId, Long userId) {
        return findById(orderItemId).getOrder().getUser().getId().equals(userId);
    }

    public OrderItem create(OrderItem item, Long orderId, Long productId) {
        Order order = orderService.findById(orderId);
        Product product = productService.findById(productId);
        item.setProduct(product);
        item.setPrice(product.getPrice());
        item.setOrder(order);
        OrderItem saved = orderItemRepository.save(item);
        order.getOrderItems().add(saved);
        orderService.recalculateTotal(order);
        return saved;
    }

    public OrderItem update(Long id, int quantity) {
        OrderItem existing = findById(id);
        existing.setQuantity(quantity);
        orderService.recalculateTotal(existing.getOrder());
        return existing;
    }

    public void delete(Long id) {
        OrderItem existing = findById(id);
        Order order = existing.getOrder();
        order.getOrderItems().remove(existing);
        orderService.recalculateTotal(order);
    }
}
