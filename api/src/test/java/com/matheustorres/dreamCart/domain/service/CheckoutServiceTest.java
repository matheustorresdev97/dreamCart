package com.matheustorres.dreamCart.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.matheustorres.dreamCart.domain.enums.OrderStatus;
import com.matheustorres.dreamCart.domain.exception.EmptyCartException;
import com.matheustorres.dreamCart.domain.model.Cart;
import com.matheustorres.dreamCart.domain.model.CartItem;
import com.matheustorres.dreamCart.domain.model.Order;
import com.matheustorres.dreamCart.domain.model.Product;
import com.matheustorres.dreamCart.domain.model.User;

@ExtendWith(MockitoExtension.class)
class CheckoutServiceTest {

    @Mock
    private CartService cartService;

    @Mock
    private OrderService orderService;

    @Mock
    private ProductService productService;

    @InjectMocks
    private CheckoutService checkoutService;

    @Test
    void checkoutThrowsWhenCartIsEmpty() {
        Cart cart = new Cart();
        when(cartService.findByUserId(1L)).thenReturn(cart);

        assertThatThrownBy(() -> checkoutService.checkout(1L))
                .isInstanceOf(EmptyCartException.class);
    }

    @Test
    void checkoutConvertsCartIntoOrderDecreasesStockAndClearsCart() {
        User user = new User();
        user.setId(1L);

        Product product = new Product();
        product.setId(10L);
        product.setInventory(5);
        product.setPrice(BigDecimal.valueOf(50));

        CartItem cartItem = new CartItem();
        cartItem.setProduct(product);
        cartItem.setUnitPrice(BigDecimal.valueOf(50));
        cartItem.setQuantity(2);

        Cart cart = new Cart();
        cart.setUser(user);
        cart.addItem(cartItem);

        when(cartService.findByUserId(1L)).thenReturn(cart);
        when(productService.decreaseInventory(10L, 2)).thenReturn(product);
        when(orderService.recalculateTotal(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(cartService.save(cart)).thenReturn(cart);

        Order result = checkoutService.checkout(1L);

        assertThat(result.getUser()).isEqualTo(user);
        assertThat(result.getOrderStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(result.getOrderItems()).hasSize(1);
        assertThat(cart.getItems()).isEmpty();
        verify(productService).decreaseInventory(10L, 2);
        verify(cartService).save(cart);
    }
}
