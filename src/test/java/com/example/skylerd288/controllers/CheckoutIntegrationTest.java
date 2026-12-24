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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:checkout_test;MODE=MySQL")
@ActiveProfiles("local")
@AutoConfigureMockMvc
@Sql(statements = {
        "DELETE FROM excursion_cartitem",
        "DELETE FROM cart_items",
        "DELETE FROM carts"
}, executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class CheckoutIntegrationTest {
    private static final String CHECKOUT = "/api/checkout/purchase";

    @Autowired private MockMvc mockMvc;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private ObjectMapper objectMapper;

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
