package co.edu.uniminuto;

import co.edu.uniminuto.entity.*;
import co.edu.uniminuto.dao.*;
import co.edu.uniminuto.dto.*;
import co.edu.uniminuto.exception.*;
import co.edu.uniminuto.service.*;
import co.edu.uniminuto.security.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    private final JwtService service = new JwtService(
        Base64.getEncoder().encodeToString(new byte[32]),
        3600000L
    );

    @Test
    void shouldGenerateAndValidateToken() {
        String token = service.generateToken(1L, "passwordHash");

        assertNotNull(token);
        assertEquals(1L, service.extractUserId(token));
        assertTrue(service.matchesPassword(token, "passwordHash"));
    }

    @Test
    void shouldInvalidateTokenAfterPasswordChange() {
        String token = service.generateToken(1L, "oldHash");

        assertFalse(service.matchesPassword(token, "newHash"));
    }

    @Test
    void shouldRejectMalformedToken() {
        assertThrows(io.jsonwebtoken.JwtException.class,
            () -> service.extractUserId("invalid.token.value"));
    }

}
