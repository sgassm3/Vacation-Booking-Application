package com.example.skylerd288.services;

import com.example.skylerd288.dao.CartRepository;
import com.example.skylerd288.dao.CustomerRepository;
import com.example.skylerd288.dao.ExcursionRepository;
import com.example.skylerd288.dao.VacationRepository;
import com.example.skylerd288.entities.Cart;
import com.example.skylerd288.entities.CartItem;
import com.example.skylerd288.entities.Customer;
import com.example.skylerd288.entities.Excursion;
import com.example.skylerd288.entities.StatusType;
import com.example.skylerd288.entities.Vacation;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CheckoutServiceImpl implements CheckoutService {

    private final CartRepository cartRepository;
    private final CustomerRepository customerRepository;
    private final VacationRepository vacationRepository;
    private final ExcursionRepository excursionRepository;

    @Override
    @Transactional
    public PurchaseResponse placeOrder(Purchase purchase) {
        if (purchase.getCustomer() == null || purchase.getCustomer().getId() <= 0) {
            throw new InvalidPurchaseException("A customer ID is required.");
        }
        Cart request = purchase.getCart();
        if (request == null) {
            throw new InvalidPurchaseException("A cart is required.");
        }
        if (request.getParty_size() < 1) {
            throw new InvalidPurchaseException("Party size must be at least one.");
        }
        if (request.getPackage_price() == null || request.getPackage_price().signum() <= 0) {
            throw new InvalidPurchaseException("Package price must be greater than zero.");
        }
        if (purchase.getCartItems() == null || purchase.getCartItems().isEmpty()) {
            throw new InvalidPurchaseException("Include at least one cart item.");
        }

        Customer customer = customerRepository.findById(purchase.getCustomer().getId())
                .orElseThrow(() -> new InvalidPurchaseException("Customer does not exist."));

        Cart order = new Cart();
        order.setCustomer(customer);
        order.setParty_size(request.getParty_size());
        order.setPackage_price(request.getPackage_price());
        for (CartItem item : purchase.getCartItems()) {
            order.add(buildCartItem(item));
        }

        order.setStatus(StatusType.ordered);
        order.setOrderTrackingNumber(UUID.randomUUID().toString());
        cartRepository.save(order);
        return new PurchaseResponse(order.getOrderTrackingNumber());
    }

    private CartItem buildCartItem(CartItem request) {
        if (request == null || request.getVacation() == null || request.getVacation().getId() <= 0) {
            throw new InvalidPurchaseException("Each cart item needs a vacation ID.");
        }
        Vacation vacation = vacationRepository.findById(request.getVacation().getId())
                .orElseThrow(() -> new InvalidPurchaseException("Vacation does not exist."));

        CartItem item = new CartItem();
        item.setVacation(vacation);
        item.setExcursions(new HashSet<>());
        if (request.getExcursions() == null) {
            return item;
        }

        for (Excursion selection : request.getExcursions()) {
            if (selection == null || selection.getId() <= 0) {
                throw new InvalidPurchaseException("Each excursion needs an ID.");
            }
            Excursion excursion = excursionRepository.findById(selection.getId())
                    .orElseThrow(() -> new InvalidPurchaseException("Excursion does not exist."));
            if (excursion.getVacation() == null || excursion.getVacation().getId() != vacation.getId()) {
                throw new InvalidPurchaseException("Excursion does not belong to the selected vacation.");
            }
            item.getExcursions().add(excursion);
        }
        return item;
    }
}
