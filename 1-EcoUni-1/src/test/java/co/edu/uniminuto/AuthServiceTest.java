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
class AuthServiceTest {

    @Mock UserRepository users;
    @Mock PasswordEncoder encoder;
    @Mock JwtService jwtService;
    @Mock ServiceSupport support;
    @InjectMocks AuthService service;

    @Test
    void shouldAuthenticateValidUser() {
        User user = new User();
        user.setId(1L);
        user.setEmail("test@ecouni.com");
        user.setPassword("encoded");

        Role role = new Role();
        role.setName("USER");
        user.setRole(role);

        LoginRequest dto = new LoginRequest(
            "test@ecouni.com", "EcoTest2026!"
        );

        when(support.normalizeEmail(dto.email()))
            .thenReturn(dto.email());

        when(users.findByEmailAndActiveTrue(dto.email()))
            .thenReturn(Optional.of(user));

        when(encoder.matches(dto.password(), "encoded"))
            .thenReturn(true);

        when(jwtService.generateToken(1L, "encoded"))
            .thenReturn("test-jwt");

        AuthResponse response = service.login(dto);

        assertEquals("test-jwt", response.token());
        assertEquals("USER", response.role());
        assertEquals(1L, response.userId());
    }

    @Test
    void shouldRejectInvalidPassword() {
        User user = new User();
        user.setPassword("encoded");

        LoginRequest dto = new LoginRequest(
            "test@ecouni.com", "incorrecta"
        );

        when(support.normalizeEmail(dto.email()))
            .thenReturn(dto.email());

        when(users.findByEmailAndActiveTrue(dto.email()))
            .thenReturn(Optional.of(user));

        when(encoder.matches(dto.password(), "encoded"))
            .thenReturn(false);

        assertThrows(UnauthorizedException.class,
            () -> service.login(dto));

        verifyNoInteractions(jwtService);
    }

}
