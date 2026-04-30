package com.example.skylerd288.services;

import com.example.skylerd288.dao.CartRepository;
import com.example.skylerd288.dao.CustomerRepository;
import com.example.skylerd288.entities.Cart;
import com.example.skylerd288.entities.CartItem;
import com.example.skylerd288.entities.Customer;
import com.example.skylerd288.entities.StatusType;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.UUID;

@Service
public class CheckoutServiceImpl implements CheckoutService{

    private CartRepository cartRepository;
    private CustomerRepository customerRepository;

    //@Autowired
    /*public CheckoutServiceImpl(CartRepository cartRepository) {
        this.cartRepository = cartRepository;
    } */
    @Autowired
    public CheckoutServiceImpl(CartRepository cartRepository, CustomerRepository customerRepository) {
        this.cartRepository = cartRepository;
        this.customerRepository = customerRepository;
    }

    @Override
    @Transactional
    public PurchaseResponse placeOrder(Purchase purchase) {

        Cart cart = purchase.getCart();

        String orderTrackingNumber = generateOrderTrackingNumber();
        cart.setOrderTrackingNumber(orderTrackingNumber);

        Set<CartItem> cartItems = purchase.getCartItems();
        cartItems.forEach(item -> cart.add(item));

        Customer customer = purchase.getCustomer();
        cart.setCustomer(customer);

        customer.getCarts().add(cart);

        cart.setStatus(StatusType.ordered);

        customerRepository.save(customer);

        return new PurchaseResponse(orderTrackingNumber);

    }

    private String generateOrderTrackingNumber() {
        return UUID.randomUUID().toString();
    }
}
