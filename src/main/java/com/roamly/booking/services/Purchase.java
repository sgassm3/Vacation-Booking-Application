package com.roamly.booking.services;

import com.roamly.booking.entities.Cart;
import com.roamly.booking.entities.CartItem;
import com.roamly.booking.entities.Customer;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class Purchase {
    private Customer customer;
    private Cart cart;
    private Set<CartItem> cartItems;
}
