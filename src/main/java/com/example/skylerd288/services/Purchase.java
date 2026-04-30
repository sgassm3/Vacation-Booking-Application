package com.example.skylerd288.services;

import com.example.skylerd288.entities.Cart;
import com.example.skylerd288.entities.CartItem;
import com.example.skylerd288.entities.Customer;
import lombok.Getter;
import lombok.Setter;

import java.security.PrivateKey;
import java.util.Set;

@Getter
@Setter
public class Purchase {
    private Customer customer;
    private Cart cart;
    private Set<CartItem> cartItems;
}
