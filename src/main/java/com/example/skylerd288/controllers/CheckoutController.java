package com.example.skylerd288.controllers;

import com.example.skylerd288.services.CheckoutRequests;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.skylerd288.services.InvalidPurchaseException;
import com.example.skylerd288.services.Purchase;
import com.example.skylerd288.services.PurchaseResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;

@CrossOrigin("http://localhost:4200")
@RestController
@RequestMapping("/api/checkout")
@RequiredArgsConstructor
public class CheckoutController {
    private final CheckoutRequests checkoutRequests;
    private final ObjectMapper objectMapper;

    @PostMapping(value = "/purchase", consumes = MediaType.APPLICATION_JSON_VALUE)
    public PurchaseResponse placeOrder(@RequestHeader(value = "Idempotency-Key", required = false) String key,
                                       @RequestBody String body) throws JsonProcessingException {
        Purchase purchase = objectMapper.readValue(body, Purchase.class);
        if (purchase == null) {
            throw new InvalidPurchaseException("Provide a valid JSON purchase.");
        }
        return checkoutRequests.submit(key, body, purchase);
    }

    @ExceptionHandler(CheckoutRequests.KeyConflictException.class)
    public ProblemDetail handleKeyConflict() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "This Idempotency-Key was already used for a different purchase.");
    }

    @ExceptionHandler(InvalidPurchaseException.class)
    public ProblemDetail handleInvalidPurchase(InvalidPurchaseException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, JsonProcessingException.class})
    public ProblemDetail handleUnreadableRequest() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Provide a valid JSON purchase.");
    }
}
