package com.roamly.booking.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class FrontendController {
    // Only Angular routes use the SPA fallback. Preserve API and asset errors.
    @GetMapping({"/vacations", "/vacations/{id}", "/saved", "/cart",
            "/bookings", "/bookings/{customerId}", "/bookings/{customerId}/{tracking}"})
    public String frontend() {
        return "forward:/index.html";
    }
}
