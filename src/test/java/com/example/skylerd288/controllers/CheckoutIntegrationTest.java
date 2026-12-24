package com.example.skylerd288.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:checkout_test;MODE=MySQL")
@ActiveProfiles("local")
@AutoConfigureMockMvc
@Sql(statements = {
        "DELETE FROM checkout_requests",
        "DELETE FROM excursion_cartitem",
        "DELETE FROM cart_items",
        "DELETE FROM carts"
}, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class CheckoutIntegrationTest {
    private static final String CHECKOUT = "/api/checkout/purchase";
    private static final String BOOKING = """
            {
              "customer": {"id": 1},
              "cart": {"party_size": 1, "package_price": 495.00},
              "cartItems": [{"vacation": {"id": 1}}]
            }
            """;

    @Autowired private MockMvc mockMvc;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private ObjectMapper objectMapper;

    private MockHttpServletRequestBuilder checkout(String key, String body) {
        return post(CHECKOUT).header("Idempotency-Key", key)
                .contentType(MediaType.APPLICATION_JSON).content(body);
    }

    private String book(String key) throws Exception {
        return mockMvc.perform(checkout(key, BOOKING))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderTrackingNumber").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
    }

    @Test
    void retryReturnsOriginalResponse() throws Exception {
        String original = book("booking-1");
        assertEquals(original, book("booking-1"));
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM carts", Integer.class));
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM cart_items", Integer.class));
    }

    @Test
    void newKeyAllowsAnotherBooking() throws Exception {
        book("booking-1");
        book("Booking-1");
        assertEquals(2, jdbc.queryForObject("SELECT COUNT(*) FROM carts", Integer.class));
    }

    @Test
    void rejectsChangedPurchaseUnderSameKey() throws Exception {
        book("booking-1");
        mockMvc.perform(checkout("booking-1", BOOKING.replace("495.00", "990.00")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM carts", Integer.class));
    }

    @Test
    void invalidPurchaseDoesNotConsumeKey() throws Exception {
        mockMvc.perform(checkout("booking-1", "{}")).andExpect(status().isBadRequest());
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM checkout_requests", Integer.class));
        book("booking-1");
    }

    @Test
    void rejectsInvalidKey() throws Exception {
        mockMvc.perform(checkout("invalid key", BOOKING)).andExpect(status().isBadRequest());
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM carts", Integer.class));
    }

    @Test
    void simultaneousRetriesCreateOneOrder() throws Exception {
        var workers = Executors.newFixedThreadPool(2);
        var start = new CyclicBarrier(2);
        try {
            Callable<String> request = () -> {
                start.await(5, TimeUnit.SECONDS);
                return book("booking-1");
            };
            var first = workers.submit(request);
            var second = workers.submit(request);
            assertEquals(first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS));
            assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM carts", Integer.class));
        } finally {
            workers.shutdownNow();
        }
    }

    @Test
    void savesBookingAndReturnsItsTrackingNumber() throws Exception {
        String purchase = """
                {
                  "customer": {"id": 1, "firstName": "Changed"},
                  "cart": {"party_size": 1, "package_price": 550.00},
                  "cartItems": [{"vacation": {"id": 1}, "excursions": [{"id": 1}]}]
                }
                """;

        String response = mockMvc.perform(post(CHECKOUT)
                        .contentType(MediaType.APPLICATION_JSON).content(purchase))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderTrackingNumber").isNotEmpty())
                .andReturn().getResponse().getContentAsString();

        String trackingNumber = objectMapper.readTree(response).get("orderTrackingNumber").asText();
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM carts", Integer.class));
        assertEquals(1, jdbc.queryForObject("""
                SELECT COUNT(*)
                FROM carts c
                JOIN cart_items i ON i.cart_id = c.cart_id
                JOIN excursion_cartitem e ON e.cart_item_id = i.cart_item_id
                WHERE c.order_tracking_number = ? AND c.status = 'ordered'
                  AND c.customer_id = 1 AND c.party_size = 1 AND c.package_price = 550.00
                  AND i.vacation_id = 1 AND e.excursion_id = 1
                """, Integer.class, trackingNumber));
        assertEquals("Alex", jdbc.queryForObject(
                "SELECT customer_first_name FROM customers WHERE customer_id = 1", String.class));
    }

    @Test
    void rejectsClientSuppliedVacationPrice() throws Exception {
        assertRejected("""
                {
                  "customer": {"id": 1},
                  "cart": {"party_size": 1, "package_price": 1.00},
                  "cartItems": [{"vacation": {"id": 1, "travel_price": 1.00}}]
                }
                """, "Package price does not match the current total.");
    }

    @Test
    void chargesEachTravelerForBothVacationsAndTheHike() throws Exception {
        // Two travelers at $495 + $55 + $695 each.
        String purchase = """
                {
                  "customer": {"id": 1},
                  "cart": {"party_size": 2, "package_price": 2490},
                  "cartItems": [
                    {"vacation": {"id": 1}, "excursions": [{"id": 1}]},
                    {"vacation": {"id": 2}}
                  ]
                }
                """;
        mockMvc.perform(checkout("two-travelers", purchase)).andExpect(status().isOk());
        assertEquals(1, jdbc.queryForObject(
                "SELECT COUNT(*) FROM carts WHERE package_price = 2490.00", Integer.class));
        assertEquals(2, jdbc.queryForObject("SELECT COUNT(*) FROM cart_items", Integer.class));
    }

    @Test
    void blocksDirectPriceEditsAndOrderCreation() throws Exception {
        mockMvc.perform(patch("/api/vacations/1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"travel_price\": 1}"))
                .andExpect(status().isMethodNotAllowed());
        mockMvc.perform(post("/api/carts").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"package_price\": 1}"))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    void rejectsMalformedJson() throws Exception {
        assertRejected("{", "Provide a valid JSON purchase.");
    }

    @Test
    void rejectsUnknownCustomer() throws Exception {
        assertRejected("""
                {
                  "customer": {"id": 999},
                  "cart": {"party_size": 1, "package_price": 495.00},
                  "cartItems": [{"vacation": {"id": 1}}]
                }
                """, "Customer does not exist.");
    }

    @Test
    void rejectsEntireOrderWhenOneExcursionBelongsToAnotherVacation() throws Exception {
        assertRejected("""
                {
                  "customer": {"id": 1},
                  "cart": {"party_size": 1, "package_price": 1275.00},
                  "cartItems": [
                    {"vacation": {"id": 2}},
                    {"vacation": {"id": 1}, "excursions": [{"id": 2}]}
                  ]
                }
                """, "Excursion does not belong to the selected vacation.");
    }

    private void assertRejected(String purchase, String reason) throws Exception {
        mockMvc.perform(post(CHECKOUT).contentType(MediaType.APPLICATION_JSON).content(purchase))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value(reason));

        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM carts", Integer.class));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM cart_items", Integer.class));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM excursion_cartitem", Integer.class));
    }
}
