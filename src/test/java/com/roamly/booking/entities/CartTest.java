package com.roamly.booking.entities;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CartTest {
    @Test
    void linksItemToCartEvenWhenCollectionIsMissing() {
        Cart cart = new Cart();
        cart.setCartItem(null);
        CartItem item = new CartItem();

        cart.add(item);

        assertTrue(cart.getCartItem().contains(item));
        assertSame(cart, item.getCart());
    }
}
