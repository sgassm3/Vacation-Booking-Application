package com.roamly.booking.services;

public interface CheckoutService {
    PurchaseResponse placeOrder(Purchase purchase);
}
