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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CheckoutServiceImplTest {
    @Mock private CartRepository cartRepository;
    @Mock private CustomerRepository customerRepository;
    @Mock private VacationRepository vacationRepository;
    @Mock private ExcursionRepository excursionRepository;
    @InjectMocks private CheckoutServiceImpl checkoutService;

    private final Purchase purchase = new Purchase();
    private final CartItem item = new CartItem();
    private final Customer customer = new Customer();
    private final Vacation vacation = new Vacation();

    @BeforeEach
    void setUpPurchase() {
        customer.setId(1L);
        customer.setFirstName("Alex");
        vacation.setId(2L);
        vacation.setTravel_price(new BigDecimal("495.00"));

        Customer requestedCustomer = new Customer();
        requestedCustomer.setId(1L);
        purchase.setCustomer(requestedCustomer);

        Cart cart = new Cart();
        cart.setParty_size(2);
        cart.setPackage_price(new BigDecimal("990.00"));
        purchase.setCart(cart);

        Vacation requestedVacation = new Vacation();
        requestedVacation.setId(2L);
        item.setVacation(requestedVacation);
        purchase.setCartItems(Set.of(item));
    }

    private void givenExistingCustomerAndVacation() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(vacationRepository.findById(2L)).thenReturn(Optional.of(vacation));
    }

    private Cart savedOrder() {
        ArgumentCaptor<Cart> order = ArgumentCaptor.forClass(Cart.class);
        verify(cartRepository).save(order.capture());
        return order.getValue();
    }

    private void assertRejected(String reason) {
        InvalidPurchaseException error = assertThrows(InvalidPurchaseException.class,
                () -> checkoutService.placeOrder(purchase));
        assertEquals(reason, error.getMessage());
        verify(cartRepository, never()).save(any());
        verify(customerRepository, never()).save(any());
    }

    @Test
    void createsOrderWithoutExcursionsAndPreservesCustomerDetails() {
        givenExistingCustomerAndVacation();
        purchase.getCustomer().setFirstName("Changed");
        purchase.getCart().setOrderTrackingNumber("client-supplied");
        purchase.getCart().setStatus(StatusType.canceled);

        PurchaseResponse response = checkoutService.placeOrder(purchase);

        Cart order = savedOrder();
        assertSame(customer, order.getCustomer());
        assertEquals("Alex", customer.getFirstName());
        verify(customerRepository, never()).save(any());
        assertEquals(2, order.getParty_size());
        assertEquals(new BigDecimal("990.00"), order.getPackage_price());
        assertEquals(StatusType.ordered, order.getStatus());
        assertFalse(response.getOrderTrackingNumber().isBlank());
        assertNotEquals("client-supplied", response.getOrderTrackingNumber());
        assertEquals(response.getOrderTrackingNumber(), order.getOrderTrackingNumber());
        assertEquals(1, order.getCartItem().size());
        CartItem savedItem = order.getCartItem().iterator().next();
        assertSame(order, savedItem.getCart());
        assertSame(vacation, savedItem.getVacation());
        assertTrue(savedItem.getExcursions().isEmpty());
    }

    private void requestExcursion(long id) {
        Excursion selection = new Excursion();
        selection.setId(id);
        item.setExcursions(Set.of(selection));
    }

    @Test
    void includesExcursionFromSelectedVacation() {
        givenExistingCustomerAndVacation();
        purchase.getCart().setPackage_price(new BigDecimal("1100.5"));
        requestExcursion(3L);
        Excursion excursion = new Excursion();
        excursion.setId(3L);
        excursion.setExcursion_price(new BigDecimal("55.25"));
        excursion.setVacation(vacation);
        when(excursionRepository.findById(3L)).thenReturn(Optional.of(excursion));

        checkoutService.placeOrder(purchase);

        Cart order = savedOrder();
        assertEquals(new BigDecimal("1100.50"), order.getPackage_price());
        CartItem savedItem = order.getCartItem().iterator().next();
        assertEquals(Set.of(excursion), savedItem.getExcursions());
    }

    @ParameterizedTest
    @ValueSource(strings = {"1.00", "990.01"})
    void rejectsIncorrectTotals(BigDecimal submittedPrice) {
        givenExistingCustomerAndVacation();
        purchase.getCart().setPackage_price(submittedPrice);
        assertRejected("Package price does not match the current total.");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"-0.01"})
    void rejectsInvalidCatalogPrices(BigDecimal price) {
        givenExistingCustomerAndVacation();
        vacation.setTravel_price(price);
        assertRejected("A selected item has no valid catalog price.");
    }

    @Test
    void rejectsMissingCustomer() {
        purchase.setCustomer(null);
        assertRejected("A customer ID is required.");
    }

    @Test
    void rejectsUnknownCustomer() {
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());
        assertRejected("Customer does not exist.");
    }

    @Test
    void rejectsMissingCart() {
        purchase.setCart(null);
        assertRejected("A cart is required.");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejectsNonPositivePartySize(int size) {
        purchase.getCart().setParty_size(size);
        assertRejected("Party size must be at least one.");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"0.00", "-0.01"})
    void rejectsMissingOrNonPositivePrice(BigDecimal price) {
        purchase.getCart().setPackage_price(price);
        assertRejected("Package price must be greater than zero.");
    }

    @Test
    void rejectsEmptyCart() {
        purchase.setCartItems(Set.of());
        assertRejected("Include at least one cart item.");
    }

    @Test
    void rejectsMissingVacation() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        item.setVacation(null);
        assertRejected("Each cart item needs a vacation ID.");
    }

    @Test
    void rejectsUnknownVacation() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(vacationRepository.findById(2L)).thenReturn(Optional.empty());
        assertRejected("Vacation does not exist.");
    }

    @Test
    void rejectsMissingExcursionId() {
        givenExistingCustomerAndVacation();
        requestExcursion(0L);
        assertRejected("Each excursion needs an ID.");
    }

    @Test
    void rejectsUnknownExcursion() {
        givenExistingCustomerAndVacation();
        requestExcursion(3L);
        when(excursionRepository.findById(3L)).thenReturn(Optional.empty());
        assertRejected("Excursion does not exist.");
    }

    @Test
    void rejectsExcursionFromAnotherVacation() {
        givenExistingCustomerAndVacation();
        requestExcursion(3L);
        Vacation otherVacation = new Vacation();
        otherVacation.setId(4L);
        Excursion excursion = new Excursion();
        excursion.setId(3L);
        excursion.setVacation(otherVacation);
        when(excursionRepository.findById(3L)).thenReturn(Optional.of(excursion));

        assertRejected("Excursion does not belong to the selected vacation.");
    }
}
