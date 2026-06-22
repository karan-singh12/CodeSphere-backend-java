package com.kscode.ai.security;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Lightweight principal stored in the SecurityContext after JWT validation.
 * Equivalent to the { userId, email } object in the TypeScript auth middleware.
 */
@Data
@AllArgsConstructor
public class AuthPrincipal {
    private final String userId;
    private final String email;
}
