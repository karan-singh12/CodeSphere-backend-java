package com.kscode.ai.service;

import com.kscode.ai.dto.auth.AuthDto;
import com.kscode.ai.entity.User;
import com.kscode.ai.repository.InferenceLogRepository;
import com.kscode.ai.repository.UserRepository;
import com.kscode.ai.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final InferenceLogRepository inferenceLogRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    // ─── Sign Up ─────────────────────────────────────────────────────────────

    @Transactional
    public AuthDto.AuthPayload signUp(String name, String email, String password) {
        String normalizedEmail = email.toLowerCase().trim();
        if (userRepository.findByEmail(normalizedEmail).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }

        String passwordHash = passwordEncoder.encode(password);
        User user = User.builder()
                .id(generateCuid())
                .name(name != null && !name.isBlank() ? name.trim() : "User")
                .email(normalizedEmail)
                .passwordHash(passwordHash)
                .build();

        userRepository.save(user);

        String token = jwtUtil.generateToken(user.getId(), user.getEmail());
        return buildPayload(token, user, 0L);
    }

    // ─── Login ───────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public AuthDto.AuthPayload login(String email, String password) {
        String normalizedEmail = email.toLowerCase().trim();
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new IllegalArgumentException("Invalid login credentials"));

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid login credentials");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getEmail());
        long tokenUsage = inferenceLogRepository.totalTokenUsageForUser(user.getId());
        return buildPayload(token, user, tokenUsage);
    }

    // ─── Profile ─────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public AuthDto.UserProfile getProfile(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        long tokenUsage = inferenceLogRepository.totalTokenUsageForUser(userId);
        return toProfile(user, tokenUsage);
    }

    @Transactional
    public AuthDto.UserProfile updateProfile(String userId, String name, String email) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (email != null) {
            String normalizedEmail = email.toLowerCase().trim();
            if (userRepository.existsByEmailAndIdNot(normalizedEmail, userId)) {
                throw new IllegalArgumentException("Email already in use");
            }
            user.setEmail(normalizedEmail);
        }

        if (name != null) {
            user.setName(name.trim());
        }

        userRepository.save(user);
        return toProfile(user, 0L);
    }

    @Transactional
    public AuthDto.UserProfile upgradePlan(String userId, String plan) {
        if (!plan.equals("starter") && !plan.equals("pro")) {
            throw new IllegalArgumentException("Invalid plan choice");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setPlan(plan);
        user.setCredits(plan.equals("pro") ? 100 : 30);
        userRepository.save(user);
        return toProfile(user, 0L);
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private AuthDto.AuthPayload buildPayload(String token, User user, long tokenUsage) {
        return AuthDto.AuthPayload.builder()
                .token(token)
                .user(toProfile(user, tokenUsage))
                .build();
    }

    private AuthDto.UserProfile toProfile(User user, long tokenUsage) {
        return AuthDto.UserProfile.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .imageUrl(user.getImageUrl())
                .credits(user.getCredits())
                .plan(user.getPlan())
                .tokenUsage(tokenUsage)
                .build();
    }

    /** Simple CUID-style unique ID using UUID (good enough for porting purposes). */
    private String generateCuid() {
        return "c" + UUID.randomUUID().toString().replace("-", "").substring(0, 24);
    }
}
