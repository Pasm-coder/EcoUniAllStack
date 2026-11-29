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
class RedemptionServiceTest {

    @Mock RedemptionRepository repository;
    @Mock RewardRepository rewards;
    @Mock DeliveryDetailRepository details;
    @Mock ServiceSupport support;
    @Mock EntityManager em;
    @InjectMocks RedemptionService service;

    private Reward prepareRedemption(int stock) {
        User user = new User();
        user.setId(1L);
        user.setActive(true);

        Role role = new Role();
        role.setName("USER");
        user.setRole(role);

        Reward reward = new Reward();
        reward.setActive(true);
        reward.setPointsCost(40);
        reward.setStock(stock);

        when(em.find(User.class, 1L,
            LockModeType.PESSIMISTIC_WRITE)).thenReturn(user);

        when(rewards.findByIdForUpdate(1L))
            .thenReturn(Optional.of(reward));

        return reward;
    }

    @Test
    void shouldCalculateBalance() {
        when(details.sumEarnedPointsByUserId(1L))
            .thenReturn(new BigDecimal("65"));

        when(repository.sumSpentPointsByUserId(1L))
            .thenReturn(40L);

        assertEquals(0, new BigDecimal("25")
            .compareTo(service.balance(1L)));
    }

    @Test
    void shouldRedeemRewardAndReduceStock() {
        Reward reward = prepareRedemption(10);

        when(details.sumEarnedPointsByUserId(1L))
            .thenReturn(new BigDecimal("65"));

        when(repository.sumSpentPointsByUserId(1L))
            .thenReturn(0L);

        when(repository.save(any(Redemption.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Redemption result = service.redeem(
            1L, new RedemptionRequest(1L));

        assertEquals(40, result.getSpentPoints());
        assertEquals(9, reward.getStock());
        verify(rewards).save(reward);
    }

    @Test
    void shouldRejectInsufficientBalance() {
        Reward reward = prepareRedemption(10);

        when(details.sumEarnedPointsByUserId(1L))
            .thenReturn(new BigDecimal("25"));

        when(repository.sumSpentPointsByUserId(1L))
            .thenReturn(0L);

        assertThrows(BusinessException.class,
            () -> service.redeem(1L, new RedemptionRequest(1L)));

        assertEquals(10, reward.getStock());
        verify(repository, never()).save(any(Redemption.class));
        verify(rewards, never()).save(any(Reward.class));
    }

    @Test
    void shouldRejectRewardWithoutStock() {
        Reward reward = prepareRedemption(0);

        assertThrows(BusinessException.class,
            () -> service.redeem(1L, new RedemptionRequest(1L)));

        assertEquals(0, reward.getStock());
        verify(repository, never()).save(any(Redemption.class));
    }

}
