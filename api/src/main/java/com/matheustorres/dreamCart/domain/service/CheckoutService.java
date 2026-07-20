package com.matheustorres.dreamCart.domain.service;

import java.time.LocalDate;
import java.util.HashSet;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.matheustorres.dreamCart.domain.enums.OrderStatus;
import com.matheustorres.dreamCart.domain.exception.EmptyCartException;
import com.matheustorres.dreamCart.domain.model.Cart;
import com.matheustorres.dreamCart.domain.model.CartItem;
import com.matheustorres.dreamCart.domain.model.Order;
import com.matheustorres.dreamCart.domain.model.OrderItem;
import com.matheustorres.dreamCart.domain.model.Product;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CheckoutService {

    private final CartService cartService;
    private final OrderService orderService;
    private final ProductService productService;

    @Transactional
    public Order checkout(Long userId) {
        Cart cart = cartService.findByUserId(userId);

        if (cart.getItems().isEmpty()) {
            throw new EmptyCartException("Carrinho vazio, não é possível finalizar a compra");
        }

        Order order = new Order();
        order.setUser(cart.getUser());
        order.setOrderDate(LocalDate.now());
        order.setOrderStatus(OrderStatus.PENDING);
        order.setOrderItems(new HashSet<>());

        for (CartItem cartItem : cart.getItems()) {
            Product product = productService.decreaseInventory(cartItem.getProduct().getId(),
                    cartItem.getQuantity());

            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(cartItem.getUnitPrice());
            orderItem.setOrder(order);
            order.getOrderItems().add(orderItem);
        }

        Order savedOrder = orderService.recalculateTotal(order);

        cart.clearCart();
        cartService.save(cart);

        return savedOrder;
    }
}
