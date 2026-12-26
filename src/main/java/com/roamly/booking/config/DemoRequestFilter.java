package com.roamly.booking.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Profile("demo")
public class DemoRequestFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String method = request.getMethod();
        boolean checkout = method.equals("POST") && request.getRequestURI().equals("/api/checkout/purchase");
        if (!checkout && !method.equals("GET") && !method.equals("HEAD")) {
            response.sendError(405);
            return;
        }
        if (checkout && (request.getContentLengthLong() < 0 || request.getContentLengthLong() > 16384)) {
            response.sendError(413);
            return;
        }
        chain.doFilter(request, response);
    }
}
