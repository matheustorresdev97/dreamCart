package com.matheustorres.dreamCart.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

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
import com.matheustorres.dreamCart.domain.model.Order;
import com.matheustorres.dreamCart.domain.model.OrderItem;
import com.matheustorres.dreamCart.domain.model.Product;
import com.matheustorres.dreamCart.domain.model.User;
import com.matheustorres.dreamCart.domain.repository.OrderItemRepository;

@ExtendWith(MockitoExtension.class)
class OrderItemServiceTest {

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private OrderService orderService;

    @Mock
    private ProductService productService;

    @InjectMocks
    private OrderItemService orderItemService;

    @Test
    void findAllReturnsPageFromRepository() {
        OrderItem item = new OrderItem();
        Pageable pageable = PageRequest.of(0, 10);
        when(orderItemRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(item)));

        Page<OrderItem> result = orderItemService.findAll(pageable);

        assertThat(result.getContent()).containsExactly(item);
    }

    @Test
    void findByIdReturnsOrderItemWhenFound() {
        OrderItem item = new OrderItem();
        when(orderItemRepository.findById(1L)).thenReturn(Optional.of(item));

        OrderItem result = orderItemService.findById(1L);

        assertThat(result).isEqualTo(item);
    }

    @Test
    void findByIdThrowsWhenNotFound() {
        when(orderItemRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderItemService.findById(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void isOwnerReturnsTrueWhenOrderItemBelongsToUser() {
        User user = new User();
        user.setId(3L);
        Order order = new Order();
        order.setUser(user);
        OrderItem item = new OrderItem();
        item.setOrder(order);
        when(orderItemRepository.findById(1L)).thenReturn(Optional.of(item));

        assertThat(orderItemService.isOwner(1L, 3L)).isTrue();
    }

    @Test
    void isOwnerReturnsFalseWhenOrderItemBelongsToAnotherUser() {
        User user = new User();
        user.setId(3L);
        Order order = new Order();
        order.setUser(user);
        OrderItem item = new OrderItem();
        item.setOrder(order);
        when(orderItemRepository.findById(1L)).thenReturn(Optional.of(item));

        assertThat(orderItemService.isOwner(1L, 99L)).isFalse();
    }

    @Test
    void createResolvesOrderAndProductAddsItemAndRecalculatesTotal() {
        Order order = new Order();
        order.setOrderItems(new HashSet<>());
        Product product = new Product();
        product.setPrice(BigDecimal.valueOf(100));
        OrderItem item = new OrderItem();
        item.setQuantity(3);

        when(orderService.findById(1L)).thenReturn(order);
        when(productService.findById(2L)).thenReturn(product);
        when(orderItemRepository.save(item)).thenReturn(item);
        when(orderService.recalculateTotal(order)).thenReturn(order);

        OrderItem result = orderItemService.create(item, 1L, 2L);

        assertThat(result.getProduct()).isEqualTo(product);
        assertThat(result.getPrice()).isEqualByComparingTo(BigDecimal.valueOf(100));
        assertThat(result.getOrder()).isEqualTo(order);
        assertThat(order.getOrderItems()).contains(item);
        verify(orderService).recalculateTotal(order);
    }

    @Test
    void updateChangesQuantityAndRecalculatesOrderTotal() {
        Order order = new Order();
        OrderItem existing = new OrderItem();
        existing.setOrder(order);
        existing.setQuantity(1);

        when(orderItemRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(orderService.recalculateTotal(order)).thenReturn(order);

        OrderItem result = orderItemService.update(5L, 7);

        assertThat(result.getQuantity()).isEqualTo(7);
        verify(orderService).recalculateTotal(order);
    }

    @Test
    void deleteRemovesItemFromOrderAndRecalculatesTotal() {
        Order order = new Order();
        Set<OrderItem> items = new HashSet<>();
        OrderItem existing = new OrderItem();
        existing.setOrder(order);
        items.add(existing);
        order.setOrderItems(items);

        when(orderItemRepository.findById(9L)).thenReturn(Optional.of(existing));
        when(orderService.recalculateTotal(order)).thenReturn(order);

        orderItemService.delete(9L);

        assertThat(order.getOrderItems()).doesNotContain(existing);
        verify(orderService).recalculateTotal(order);
    }
}
