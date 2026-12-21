package com.logistiq.auth;

import com.logistiq.audit.AuditService;
import com.logistiq.auth.AuthDtos.*;
import com.logistiq.exception.AppException;
import com.logistiq.organisation.Organisation;
import com.logistiq.organisation.OrganisationRepository;
import com.logistiq.security.AuthenticatedUser;
import com.logistiq.security.JwtService;
import com.logistiq.user.Role;
import com.logistiq.user.RoleRepository;
import com.logistiq.user.User;
import com.logistiq.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final OrganisationRepository organisationRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final AuditService auditService;
    private final JavaMailSender mailSender;
    @Value("${logistiq.frontend-url}") private String frontendUrl;
    @Value("${logistiq.mail-from}") private String mailFrom;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmailIgnoreCase(req.email())) {
            throw AppException.conflict("An account with this email already exists.");
        }

        Organisation org = organisationRepository.save(Organisation.builder()
                .name(req.organisationName().trim())
                .email(req.email().trim().toLowerCase())
                .phone(req.phone())
                .city(req.city())
                .province(req.province())
                .country("South Africa")
                .currency("ZAR")
                .active(true)
                .build());

        Role adminRole = roleRepository.findByName("ADMIN")
                .orElseThrow(() -> AppException.badRequest("ADMIN role is not configured."));

        User user = userRepository.save(User.builder()
                .organisation(org)
                .role(adminRole)
                .firstName(req.firstName().trim())
                .lastName(req.lastName().trim())
                .email(req.email().trim().toLowerCase())
                .passwordHash(passwordEncoder.encode(req.password()))
                .phone(req.phone())
                .active(true)
                .lastLoginAt(Instant.now())
                .build());

        auditService.log(org.getId(), user.getId(), "USER_REGISTERED", "USER", user.getId().toString(),
                "Registered organisation " + org.getName());

        return issueTokens(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.email().trim().toLowerCase(), req.password())
        );

        User user = userRepository.findByEmailIgnoreCase(req.email().trim())
                .orElseThrow(() -> AppException.unauthorized("Invalid email or password."));
        if (!user.isActive()) {
            throw AppException.forbidden("This account has been deactivated.");
        }

        user.setLastLoginAt(Instant.now());
        userRepository.save(user);
        auditService.log(user.getOrganisation().getId(), user.getId(), "USER_LOGIN", "USER", user.getId().toString(), "Login successful");
        return issueTokens(user);
    }

    @Transactional
    public AuthResponse refresh(RefreshRequest req) {
        RefreshToken existing = refreshTokenRepository.findByToken(req.refreshToken())
                .orElseThrow(() -> AppException.unauthorized("Invalid refresh token."));

        if (existing.isRevoked() || existing.getExpiresAt().isBefore(Instant.now())) {
            refreshTokenRepository.revokeAllByUserId(existing.getUser().getId());
            throw AppException.unauthorized("Refresh token expired or revoked. Please sign in again.");
        }

        String newTokenStr = jwtService.generateRefreshTokenString();
        existing.setRevoked(true);
        existing.setReplacedBy(newTokenStr);
        refreshTokenRepository.save(existing);

        User user = existing.getUser();
        refreshTokenRepository.save(RefreshToken.builder()
                .user(user)
                .token(newTokenStr)
                .expiresAt(Instant.now().plusMillis(jwtService.getRefreshExpirationMs()))
                .revoked(false)
                .build());

        String accessToken = jwtService.generateAccessToken(toPrincipal(user));
        return new AuthResponse(accessToken, newTokenStr, jwtService.getAccessExpirationMs(), toSummary(user));
    }

    @Transactional
    public void logout(LogoutRequest req) {
        if (req != null && req.refreshToken() != null && !req.refreshToken().isBlank()) {
            refreshTokenRepository.findByToken(req.refreshToken()).ifPresent(rt -> {
                rt.setRevoked(true);
                refreshTokenRepository.save(rt);
            });
        }
    }

    @Transactional
    public void forgotPassword(ForgotPasswordRequest req) {
        userRepository.findByEmailIgnoreCase(req.email().trim()).ifPresent(user -> {
            String token = UUID.randomUUID().toString();
            user.setResetToken(token);
            user.setResetTokenExp(Instant.now().plus(1, ChronoUnit.HOURS));
            userRepository.save(user);
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(mailFrom);
            message.setTo(user.getEmail());
            message.setSubject("Reset your LOGISTIQ password");
            message.setText("Use this link within one hour to reset your password: " + frontendUrl.replaceAll("/$", "") + "/reset-password?token=" + token);
            mailSender.send(message);
        });
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest req) {
        User user = userRepository.findByResetToken(req.token())
                .orElseThrow(() -> AppException.badRequest("Invalid or expired password reset token."));

        if (user.getResetTokenExp() == null || user.getResetTokenExp().isBefore(Instant.now())) {
            throw AppException.badRequest("Password reset token has expired.");
        }

        user.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        user.setResetToken(null);
        user.setResetTokenExp(null);
        userRepository.save(user);
        refreshTokenRepository.revokeAllByUserId(user.getId());
        auditService.log(user.getOrganisation().getId(), user.getId(), "PASSWORD_RESET", "USER", user.getId().toString(), "Password reset completed");
    }

    private AuthResponse issueTokens(User user) {
        String accessToken = jwtService.generateAccessToken(toPrincipal(user));
        String refreshTokenStr = jwtService.generateRefreshTokenString();
        refreshTokenRepository.save(RefreshToken.builder()
                .user(user)
                .token(refreshTokenStr)
                .expiresAt(Instant.now().plusMillis(jwtService.getRefreshExpirationMs()))
                .revoked(false)
                .build());
        return new AuthResponse(accessToken, refreshTokenStr, jwtService.getAccessExpirationMs(), toSummary(user));
    }

    private AuthenticatedUser toPrincipal(User user) {
        return new AuthenticatedUser(
                user.getId(),
                user.getOrganisation().getId(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getRole().getName(),
                user.isActive()
        );
    }

    private UserSummary toSummary(User user) {
        Organisation org = user.getOrganisation();
        return new UserSummary(
                user.getId(),
                org.getId(),
                org.getName(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole().getName(),
                org.getCurrency()
        );
    }
}
