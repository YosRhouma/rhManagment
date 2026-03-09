package com.tekup.rh_management.security;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String username;

        // Debug logging for notifications endpoints
        String requestURI = request.getRequestURI();
        if (requestURI.contains("/api/notifications")) {
            System.out.println("=== JWT Filter Debug for Notifications ===");
            System.out.println("Request URI: " + requestURI);
            System.out.println("Request Method: " + request.getMethod());
            System.out.println("Auth Header: " + (authHeader != null ? "Present" : "Missing"));
            if (authHeader != null) {
                System.out.println("Auth Header Value: " + authHeader.substring(0, Math.min(20, authHeader.length())) + "...");
            }

            // Print all headers for debugging
            System.out.println("All Headers:");
            java.util.Enumeration<String> headerNames = request.getHeaderNames();
            while (headerNames.hasMoreElements()) {
                String headerName = headerNames.nextElement();
                String headerValue = request.getHeader(headerName);
                System.out.println("  " + headerName + ": " + headerValue);
            }
        }

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            if (requestURI.contains("/api/notifications")) {
                System.out.println("No Bearer token found, skipping authentication");
                System.out.println("==========================================");
            }
            filterChain.doFilter(request, response);
            return;
        }

        jwt = authHeader.substring(7);
        username = jwtService.extractUsername(jwt);

        if (requestURI.contains("/api/notifications")) {
            System.out.println("JWT Token extracted, username: " + username);
        }

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);

                if (jwtService.isTokenValid(jwt, userDetails)) {
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );
                    authToken.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request)
                    );
                    SecurityContextHolder.getContext().setAuthentication(authToken);

                    if (requestURI.contains("/api/notifications")) {
                        System.out.println("Authentication successful for user: " + username);
                        System.out.println("User authorities: " + userDetails.getAuthorities());
                    }
                } else {
                    if (requestURI.contains("/api/notifications")) {
                        System.out.println("JWT token is invalid for user: " + username);
                    }
                }
            } catch (Exception e) {
                // Log the exception but don't throw it to avoid breaking the filter chain
                System.err.println("JWT Authentication error: " + e.getMessage());
                if (requestURI.contains("/api/notifications")) {
                    System.out.println("Exception during authentication: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        }

        if (requestURI.contains("/api/notifications")) {
            System.out.println("Final authentication status: " +
                (SecurityContextHolder.getContext().getAuthentication() != null ? "Authenticated" : "Not authenticated"));
            System.out.println("==========================================");
        }
        filterChain.doFilter(request, response);
    }
} 