package com.kscode.ai.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

public class AuthDto {

    @Data
    public static class SignUpRequest {
        private String name;

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        private String email;

        @NotBlank(message = "Password is required")
        @Size(min = 6, message = "Password must be at least 6 characters")
        private String password;
    }

    @Data
    public static class LoginRequest {
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        private String email;

        @NotBlank(message = "Password is required")
        private String password;
    }

    @Data
    public static class UpdateProfileRequest {
        private String name;

        @Email(message = "Invalid email format")
        private String email;
    }

    @Data
    public static class UpgradePlanRequest {
        @NotBlank(message = "Plan is required")
        private String plan;
    }

    @Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class UserProfile {
        private String id;
        private String name;
        private String email;
        private String imageUrl;
        private int credits;
        private String plan;
        private long tokenUsage;
    }

    @Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class AuthPayload {
        private String token;
        private UserProfile user;
    }
}
