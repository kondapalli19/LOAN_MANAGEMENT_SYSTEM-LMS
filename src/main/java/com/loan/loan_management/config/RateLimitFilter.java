package com.loan.loan_management.config;

import com.loan.loan_management.service.RateLimitService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

    private final RateLimitService rateLimitService;

    @Override
    protected void doFilterInternal(
            final HttpServletRequest request,
            final HttpServletResponse response,
            final FilterChain filterChain)
            throws ServletException, IOException {

        String clientKey = getClientKey(request);

        boolean allowed =
                rateLimitService.isAllowed(clientKey);

        if (!allowed) {

            response.setStatus(429);

            response.setHeader(
                    "Retry-After",
                    "60"
            );

            response.setContentType("application/json");

            response.getWriter().write("""
                    {
                      "status": "ERROR",
                      "message": "Too many requests. Please try again later."
                    }
                    """);

            return;
        }

        filterChain.doFilter(request, response);
    }

    private String getClientKey(
            final HttpServletRequest request) {

        String user = request.getRemoteUser();

        if (user != null) {
            return "rate-limit:user:" + user;
        }

        return "rate-limit:ip:" + request.getRemoteAddr();
    }
}