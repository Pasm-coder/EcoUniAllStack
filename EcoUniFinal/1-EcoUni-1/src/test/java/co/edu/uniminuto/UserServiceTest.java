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
class UserServiceTest {

    @Mock UserRepository repository;
    @Mock ServiceSupport support;
    @InjectMocks UserService service;

    @Test
    void shouldRejectDuplicateEmail() {
        RegisterRequest dto = new RegisterRequest(
            "Usuario", "Prueba", "test@ecouni.com",
            "EcoTest2026!", "3101234567", "Bogota"
        );

        when(support.normalizeEmail(dto.email()))
            .thenReturn(dto.email());

        when(repository.existsByEmail(dto.email()))
            .thenReturn(true);

        assertThrows(DuplicateResourceException.class,
            () -> service.create(dto));

        verify(repository, never()).save(any(User.class));
    }

}
