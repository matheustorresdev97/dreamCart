package com.matheustorres.dreamCart.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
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

import com.matheustorres.dreamCart.domain.enums.OrderStatus;
import com.matheustorres.dreamCart.domain.exception.ResourceNotFoundException;
import com.matheustorres.dreamCart.domain.model.Order;
import com.matheustorres.dreamCart.domain.model.OrderItem;
import com.matheustorres.dreamCart.domain.model.User;
import com.matheustorres.dreamCart.domain.repository.OrderRepository;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private OrderService orderService;

    @Test
    void findAllReturnsPageFromRepository() {
        Order order = new Order();
        Pageable pageable = PageRequest.of(0, 10);
        when(orderRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(order)));

        Page<Order> result = orderService.findAll(pageable);

        assertThat(result.getContent()).containsExactly(order);
    }

    @Test
    void findByIdReturnsOrderWhenFound() {
        Order order = new Order();
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        Order result = orderService.findById(1L);

        assertThat(result).isEqualTo(order);
    }

    @Test
    void findByIdThrowsWhenNotFound() {
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.findById(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void findByUserIdDelegatesToRepository() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Order> page = new PageImpl<>(List.of(new Order()));
        when(orderRepository.findByUserId(1L, pageable)).thenReturn(page);

        Page<Order> result = orderService.findByUserId(1L, pageable);

        assertThat(result).isEqualTo(page);
    }

    @Test
    void isOwnerReturnsTrueWhenOrderBelongsToUser() {
        User user = new User();
        user.setId(3L);
        Order order = new Order();
        order.setUser(user);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThat(orderService.isOwner(1L, 3L)).isTrue();
    }

    @Test
    void isOwnerReturnsFalseWhenOrderBelongsToAnotherUser() {
        User user = new User();
        user.setId(3L);
        Order order = new Order();
        order.setUser(user);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThat(orderService.isOwner(1L, 99L)).isFalse();
    }

    @Test
    void createResolvesUserSetsDefaultsAndSaves() {
        User user = new User();
        user.setId(3L);
        Order order = new Order();
        when(userService.findById(3L)).thenReturn(user);
        when(orderRepository.save(order)).thenReturn(order);

        Order result = orderService.create(order, 3L);

        assertThat(result.getUser()).isEqualTo(user);
        assertThat(result.getOrderStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(result.getTotalAmount()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(result.getOrderDate()).isEqualTo(LocalDate.now());
        verify(orderRepository).save(order);
    }

    @Test
    void updateStatusChangesStatusOfExistingOrder() {
        Order existing = new Order();
        existing.setOrderStatus(OrderStatus.PENDING);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(orderRepository.save(existing)).thenReturn(existing);

        Order result = orderService.updateStatus(1L, OrderStatus.SHIPPED);

        assertThat(result.getOrderStatus()).isEqualTo(OrderStatus.SHIPPED);
    }

    @Test
    void deleteRemovesExistingOrder() {
        Order existing = new Order();
        when(orderRepository.findById(1L)).thenReturn(Optional.of(existing));

        orderService.delete(1L);

        verify(orderRepository).delete(existing);
    }

    @Test
    void recalculateTotalSumsItemPricesAndSaves() {
        Order order = new Order();
        OrderItem item1 = new OrderItem();
        item1.setPrice(BigDecimal.valueOf(100));
        item1.setQuantity(2);
        OrderItem item2 = new OrderItem();
        item2.setPrice(BigDecimal.valueOf(50));
        item2.setQuantity(1);
        order.setOrderItems(Set.of(item1, item2));

        when(orderRepository.save(order)).thenReturn(order);

        Order result = orderService.recalculateTotal(order);

        assertThat(result.getTotalAmount()).isEqualByComparingTo(BigDecimal.valueOf(250));
        verify(orderRepository).save(order);
    }
}
