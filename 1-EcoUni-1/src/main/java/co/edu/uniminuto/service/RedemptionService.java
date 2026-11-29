package co.edu.uniminuto.service;

import co.edu.uniminuto.entity.*;
import co.edu.uniminuto.dao.*;
import co.edu.uniminuto.dto.*;
import co.edu.uniminuto.exception.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;


@Service
@Transactional
public class RedemptionService {

    private final RedemptionRepository repository;
    private final RewardRepository rewards;
    private final DeliveryDetailRepository details;
    private final ServiceSupport support;
    private final EntityManager em;

    public RedemptionService(
            RedemptionRepository repository,
            RewardRepository rewards,
            DeliveryDetailRepository details,
            ServiceSupport support,
            EntityManager em) {

        this.repository = repository;
        this.rewards = rewards;
        this.details = details;
        this.support = support;
        this.em = em;
    }

    @Transactional(readOnly = true)
    public BigDecimal balance(Long actorId) {

        support.requireRole(actorId, "USER");

        BigDecimal earned =
            details.sumEarnedPointsByUserId(actorId);

        Long spent =
            repository.sumSpentPointsByUserId(actorId);

        if (earned == null) {
            earned = BigDecimal.ZERO;
        }

        if (spent == null) {
            spent = 0L;
        }

        return earned.subtract(
            BigDecimal.valueOf(spent));
    }

    public Redemption redeem(
            Long actorId,
            RedemptionRequest dto) {

        User user = em.find(
            User.class,
            actorId,
            LockModeType.PESSIMISTIC_WRITE
        );

        if (user == null || !user.isActive()
                || !"USER".equals(user.getRole().getName())) {

            throw new ForbiddenException(
                "Usuario no habilitado para realizar canjes");
        }

        Reward reward = rewards
            .findByIdForUpdate(dto.rewardId())
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Recompensa no encontrada"));

        if (!reward.isActive()) {
            throw new BusinessException(
                "La recompensa no está disponible");
        }

        if (reward.getStock() <= 0) {
            throw new BusinessException(
                "No hay existencias disponibles");
        }

        BigDecimal available = balance(actorId);

        BigDecimal cost =
            BigDecimal.valueOf(reward.getPointsCost());

        if (available.compareTo(cost) < 0) {

            throw new BusinessException(
                "Saldo de puntos insuficiente");
        }

        Redemption redemption = new Redemption();

        redemption.setUser(user);
        redemption.setReward(reward);
        redemption.setSpentPoints(
            reward.getPointsCost());
        redemption.setRedeemedAt(LocalDateTime.now());

        reward.setStock(reward.getStock() - 1);

        rewards.save(reward);

        return repository.save(redemption);
    }

    @Transactional(readOnly = true)
    public List<Redemption> findMine(Long actorId) {

        support.requireRole(actorId, "USER");

        return repository
            .findByUserIdOrderByRedeemedAtDesc(actorId);
    }
}
