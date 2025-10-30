package com.pump_fiction.auth_service.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

public class SecurityUtils {

    /**
     * Get the currently authenticated user's ID from the JWT token
     * @return UUID of the authenticated user
     * @throws IllegalStateException if no user is authenticated
     */
    public static UUID getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalStateException("No authenticated user found");
        }
        
        // The principal is the userId stored as a String by JwtAuthenticationFilter
        String userId = (String) authentication.getPrincipal();
        
        if (userId == null || userId.equals("anonymousUser")) {
            throw new IllegalStateException("No authenticated user found");
        }
        
        return UUID.fromString(userId);
    }

    /**
     * Check if a user is authenticated
     * @return true if user is authenticated, false otherwise
     */
    public static boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null 
            && authentication.isAuthenticated() 
            && !authentication.getPrincipal().equals("anonymousUser");
    }
}
