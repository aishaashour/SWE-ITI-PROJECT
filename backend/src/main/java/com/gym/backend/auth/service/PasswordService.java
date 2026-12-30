package com.gym.backend.auth.service;

import com.gym.backend.auth.dto.ChangePasswordRequest;
import com.gym.backend.auth.dto.ForgotPasswordRequest;
import com.gym.backend.auth.dto.MessageResponse;
import com.gym.backend.auth.dto.ResetPasswordRequest;
import com.gym.backend.auth.exception.InvalidCredentialsException;
import com.gym.backend.auth.exception.InvalidCurrentPasswordException;
import com.gym.backend.auth.exception.InvalidPasswordResetTokenException;
import com.gym.backend.auth.exception.SameNewPasswordException;
import com.gym.backend.auth.password.PasswordResetToken;
import com.gym.backend.auth.password.PasswordResetTokenRepository;
import com.gym.backend.user.User;
import com.gym.backend.user.UserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PasswordService {

    private static final Logger log = LoggerFactory.getLogger(PasswordService.class);
    private static final String GENERIC_FORGOT_RESPONSE = "If the email exists, a password reset link has been generated.";

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom secureRandom = new SecureRandom();
    private final String resetBaseUrl;
    private final Duration resetTokenTtl;

    public PasswordService(UserRepository userRepository,
                           PasswordResetTokenRepository passwordResetTokenRepository,
                           PasswordEncoder passwordEncoder,
                           @Value("${app.password-reset.base-url:http://localhost:8080/reset-password}") String resetBaseUrl,
                           @Value("${app.password-reset.expiration:30m}") Duration resetTokenTtl) {
        this.userRepository = userRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.resetBaseUrl = resetBaseUrl;
        this.resetTokenTtl = resetTokenTtl;
    }

    @Transactional
    public MessageResponse changePassword(String authenticatedEmail, ChangePasswordRequest request) {
        String normalizedEmail = normalizeEmail(authenticatedEmail);
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new InvalidCurrentPasswordException();
        }

        if (passwordEncoder.matches(request.newPassword(), user.getPasswordHash())) {
            throw new SameNewPasswordException();
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);

        Instant now = Instant.now();
        passwordResetTokenRepository.invalidateActiveTokensForUser(user.getId(), now);
        log.info("Password changed for userId={}", user.getId());
        return new MessageResponse("Password changed successfully");
    }

    @Transactional
    public MessageResponse forgotPassword(ForgotPasswordRequest request) {
        String normalizedEmail = normalizeEmail(request.email());
        userRepository.findByEmail(normalizedEmail).ifPresent(user -> {
            Instant now = Instant.now();
            passwordResetTokenRepository.invalidateActiveTokensForUser(user.getId(), now);

            String rawToken = generateRawToken();
            String tokenHash = hashToken(rawToken);
            PasswordResetToken token = new PasswordResetToken(user, tokenHash, now.plus(resetTokenTtl));
            passwordResetTokenRepository.save(token);

            String resetLink = buildResetLink(rawToken);
            // Simulated email delivery: write the single-use link to logs (outbox/log simulation). Never return it in API response.
            log.info("PASSWORD_RESET_LINK userId={} email={} expiresAt={} link={}",
                    user.getId(), user.getEmail(), token.getExpiresAt(), resetLink);
        });

        // Same response whether or not the email exists.
        return new MessageResponse(GENERIC_FORGOT_RESPONSE);
    }

    @Transactional(noRollbackFor = InvalidPasswordResetTokenException.class)
    public MessageResponse resetPassword(ResetPasswordRequest request) {
        String tokenHash = hashToken(request.token());
        Instant now = Instant.now();

        PasswordResetToken token = passwordResetTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(InvalidPasswordResetTokenException::new);

        if (token.isUsed() || token.isExpired(now)) {
            throw new InvalidPasswordResetTokenException();
        }

        // Mark used first so the link is single-use even if a later step fails.
        token.markUsed(now);
        passwordResetTokenRepository.saveAndFlush(token);

        User user = token.getUser();
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);

        // Invalidate any other active tokens for the same user.
        passwordResetTokenRepository.invalidateActiveTokensForUser(user.getId(), now);

        log.info("Password reset completed for userId={} tokenId={}", user.getId(), token.getId());
        return new MessageResponse("Password has been reset successfully");
    }

    private String generateRawToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashed);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    private String buildResetLink(String rawToken) {
        String separator = resetBaseUrl.contains("?") ? "&" : "?";
        return resetBaseUrl + separator + "token=" + rawToken;
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.strip().toLowerCase(Locale.ROOT);
    }
}
