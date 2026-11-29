
package co.edu.uniminuto.service;

import co.edu.uniminuto.dao.*;
import co.edu.uniminuto.entity.*;
import co.edu.uniminuto.dto.*;
import co.edu.uniminuto.exception.BusinessException;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
@Transactional
public class PasswordResetService {

    private final UserRepository users;
    private final PasswordResetTokenRepository tokens;
    private final EmailService emailService;
    private final ServiceSupport support;
    private final EntityManager em;

    private final SecureRandom random =
        new SecureRandom();

    @Value("${app.password-reset.expiration-minutes}")
    private long expirationMinutes;

    public PasswordResetService(
            UserRepository users,
            PasswordResetTokenRepository tokens,
            EmailService emailService,
            ServiceSupport support,
            EntityManager em) {

        this.users = users;
        this.tokens = tokens;
        this.emailService = emailService;
        this.support = support;
        this.em = em;
    }

    public void requestReset(ForgotPasswordRequest dto) {

        String email =
            support.normalizeEmail(dto.email());

        User user = users
            .findByEmailAndActiveTrue(email)
            .orElse(null);

        if (user == null) {
            return;
        }

        em.lock(user, LockModeType.PESSIMISTIC_WRITE);

        invalidateTokens(user.getId());

        byte[] bytes = new byte[32];

        random.nextBytes(bytes);

        String rawToken = Base64
            .getUrlEncoder()
            .withoutPadding()
            .encodeToString(bytes);

        PasswordResetToken token =
            new PasswordResetToken();

        token.setUser(user);
        token.setToken(hash(rawToken));

        token.setExpiresAt(
            LocalDateTime.now()
                .plusMinutes(expirationMinutes));

        token.setUsed(false);

        tokens.save(token);

        emailService.sendPasswordReset(
            user.getEmail(),
            rawToken
        );
    }

    public void resetPassword(
            ResetPasswordRequest dto) {

        PasswordResetToken initial = tokens
            .findByToken(hash(dto.token()))
            .orElseThrow(this::invalidToken);

        User user = em.find(
            User.class,
            initial.getUser().getId(),
            LockModeType.PESSIMISTIC_WRITE
        );

        em.refresh(
            initial,
            LockModeType.PESSIMISTIC_WRITE
        );

        if (initial.isUsed()
                || !initial.getExpiresAt()
                    .isAfter(LocalDateTime.now())
                || user == null
                || !user.isActive()) {

            throw invalidToken();
        }

        user.setPassword(
            support.encodePassword(dto.password()));

        users.save(user);

        invalidateTokens(user.getId());
    }

    private void invalidateTokens(Long userId) {

        for (PasswordResetToken token :
                tokens.findByUserIdAndUsedFalse(userId)) {

            token.setUsed(true);

            tokens.save(token);
        }
    }

    private BusinessException invalidToken() {

        return new BusinessException(
            "El token es inválido, expiró "
            + "o ya fue utilizado");
    }

    private String hash(String token) {

        try {

            MessageDigest digest =
                MessageDigest.getInstance("SHA-256");

            return HexFormat.of().formatHex(
                digest.digest(
                    token.getBytes(
                        StandardCharsets.UTF_8)));

        } catch (Exception ex) {

            throw new IllegalStateException(
                "No fue posible procesar el token", ex);
        }
    }
}
