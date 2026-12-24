package com.example.skylerd288.services;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class CheckoutRequests {
    private final CheckoutService checkoutService;
    private final JdbcTemplate jdbc;
    private final TransactionTemplate transaction;

    public PurchaseResponse submit(String key, String body, Purchase purchase) {
        if (key == null) {
            return checkoutService.placeOrder(purchase);
        }
        if (!key.matches("[a-zA-Z0-9_-]{1,128}")) {
            throw new InvalidPurchaseException("Use 1-128 letters, digits, underscores or hyphens for Idempotency-Key.");
        }

        // Compare keys consistently even when MySQL uses a case-insensitive collation.
        String keyHash = sha256(key);
        String bodyHash = sha256(body);
        try {
            return transaction.execute(status -> {
                // Reserve the key and save the order in the same transaction.
                jdbc.update("INSERT INTO checkout_requests (key_hash, request_hash) VALUES (?, ?)", keyHash, bodyHash);
                PurchaseResponse response = checkoutService.placeOrder(purchase);
                jdbc.update("UPDATE checkout_requests SET tracking_number = ? WHERE key_hash = ?",
                        response.getOrderTrackingNumber(), keyHash);
                return response;
            });
        } catch (DuplicateKeyException duplicate) {
            // The competing transaction has committed and our insert has rolled back.
            return jdbc.queryForObject(
                    "SELECT request_hash, tracking_number FROM checkout_requests WHERE key_hash = ?",
                    (row, index) -> {
                        if (!bodyHash.equals(row.getString("request_hash"))) {
                            throw new KeyConflictException();
                        }
                        return new PurchaseResponse(row.getString("tracking_number"));
                    }, keyHash);
        }
    }

    private String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static class KeyConflictException extends RuntimeException {
    }
}
