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
class RewardServiceTest {

    @Mock RewardRepository repository;
    @Mock ServiceSupport support;
    @InjectMocks RewardService service;

    @Test
    void shouldCreateReward() {
        when(repository.save(any(Reward.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Reward reward = service.create(2L,
            new RewardRequest("Bolsa", "Reutilizable", 40, 10));

        assertEquals("Bolsa", reward.getName());
        assertEquals(40, reward.getPointsCost());
        assertEquals(10, reward.getStock());
        assertTrue(reward.isActive());

        verify(support).requireRole(2L, "ADMIN");
    }

    @Test
    void shouldHideRewardsWithoutStock() {
        Reward available = new Reward();
        available.setStock(5);

        Reward unavailable = new Reward();
        unavailable.setStock(0);

        when(repository.findByActiveTrue())
            .thenReturn(List.of(available, unavailable));

        assertEquals(List.of(available), service.findPublic());
    }

    @Test
    void shouldDeactivateReward() {
        Reward reward = new Reward();
        reward.setActive(true);

        when(repository.findByIdForUpdate(1L))
            .thenReturn(Optional.of(reward));

        service.delete(1L, 2L);

        assertFalse(reward.isActive());
        verify(repository).save(reward);
    }

}
