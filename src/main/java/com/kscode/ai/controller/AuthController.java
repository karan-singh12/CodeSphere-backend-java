package com.kscode.ai.controller;

import com.kscode.ai.dto.ApiResponse;
import com.kscode.ai.dto.auth.AuthDto;
import com.kscode.ai.security.AuthPrincipal;
import com.kscode.ai.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /** POST /api/auth/signup */
    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<AuthDto.AuthPayload>> signUp(
            @Valid @RequestBody AuthDto.SignUpRequest req) {
        try {
            AuthDto.AuthPayload payload = authService.signUp(req.getName(), req.getEmail(), req.getPassword());
            return ResponseEntity.ok(ApiResponse.success("Signup successful", payload));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /** POST /api/auth/login */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthDto.AuthPayload>> login(
            @Valid @RequestBody AuthDto.LoginRequest req) {
        try {
            AuthDto.AuthPayload payload = authService.login(req.getEmail(), req.getPassword());
            return ResponseEntity.ok(ApiResponse.success("Login successful", payload));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /** GET /api/auth/profile */
    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<AuthDto.UserProfile>> getProfile(
            @AuthenticationPrincipal AuthPrincipal principal) {
        if (principal == null) {
            return ResponseEntity.status(401).body(ApiResponse.error("Unauthorized"));
        }
        try {
            AuthDto.UserProfile profile = authService.getProfile(principal.getUserId());
            return ResponseEntity.ok(ApiResponse.success("Profile retrieved", profile));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /** PUT /api/auth/profile */
    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<AuthDto.UserProfile>> updateProfile(
            @AuthenticationPrincipal AuthPrincipal principal,
            @RequestBody AuthDto.UpdateProfileRequest req) {
        if (principal == null) {
            return ResponseEntity.status(401).body(ApiResponse.error("Unauthorized"));
        }
        try {
            AuthDto.UserProfile profile = authService.updateProfile(
                    principal.getUserId(), req.getName(), req.getEmail());
            return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", profile));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /** POST /api/auth/upgrade */
    @PostMapping("/upgrade")
    public ResponseEntity<ApiResponse<AuthDto.UserProfile>> upgradePlan(
            @AuthenticationPrincipal AuthPrincipal principal,
            @RequestBody AuthDto.UpgradePlanRequest req) {
        if (principal == null) {
            return ResponseEntity.status(401).body(ApiResponse.error("Unauthorized"));
        }
        try {
            AuthDto.UserProfile profile = authService.upgradePlan(principal.getUserId(), req.getPlan());
            return ResponseEntity.ok(ApiResponse.success("Upgraded to " + req.getPlan() + " successfully", profile));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
