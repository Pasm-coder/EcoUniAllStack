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
@Transactional(readOnly = true)
public class HistoryService {

    private final CollectionRequestRepository requests;
    private final DeliveryRepository deliveries;
    private final DeliveryDetailRepository details;
    private final RedemptionRepository redemptions;
    private final ServiceSupport support;

    public HistoryService(
            CollectionRequestRepository requests,
            DeliveryRepository deliveries,
            DeliveryDetailRepository details,
            RedemptionRepository redemptions,
            ServiceSupport support) {

        this.requests = requests;
        this.deliveries = deliveries;
        this.details = details;
        this.redemptions = redemptions;
        this.support = support;
    }

    public record HistoryItem(
        String type,
        Long referenceId,
        LocalDateTime date,
        String description,
        BigDecimal points
    ) {}

    public record HistoryResponse(
        Long userId,
        BigDecimal earnedPoints,
        Long spentPoints,
        BigDecimal balance,
        List<HistoryItem> movements
    ) {}

    public HistoryResponse findMine(Long actorId) {

        support.requireRole(actorId, "USER");

        List<HistoryItem> movements = new ArrayList<>();

        for (CollectionRequest request :
                requests.findByUserIdOrderByRequestedAtDesc(
                    actorId)) {

            movements.add(new HistoryItem(
                "COLLECTION_REQUEST",
                request.getId(),
                request.getRequestedAt(),
                request.getStatus().name(),
                BigDecimal.ZERO
            ));
        }

        for (Delivery delivery :
                deliveries.findByUserIdOrderByDeliveredAtDesc(
                    actorId)) {

            BigDecimal points = details
                .findByDeliveryId(delivery.getId())
                .stream()
                .map(DeliveryDetail::getEarnedPoints)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            movements.add(new HistoryItem(
                "DELIVERY",
                delivery.getId(),
                delivery.getDeliveredAt(),
                "Entrega de materiales",
                points
            ));
        }

        for (Redemption redemption :
                redemptions
                    .findByUserIdOrderByRedeemedAtDesc(
                        actorId)) {

            movements.add(new HistoryItem(
                "REDEMPTION",
                redemption.getId(),
                redemption.getRedeemedAt(),
                redemption.getReward().getName(),
                BigDecimal.valueOf(
                    redemption.getSpentPoints()).negate()
            ));
        }

        movements.sort(
            Comparator.comparing(
                HistoryItem::date,
                Comparator.nullsLast(
                    Comparator.reverseOrder())
            )
        );

        BigDecimal earned =
            details.sumEarnedPointsByUserId(actorId);

        Long spent =
            redemptions.sumSpentPointsByUserId(actorId);

        if (earned == null) {
            earned = BigDecimal.ZERO;
        }

        if (spent == null) {
            spent = 0L;
        }

        BigDecimal balance =
            earned.subtract(BigDecimal.valueOf(spent));

        return new HistoryResponse(
            actorId,
            earned,
            spent,
            balance,
            movements
        );
    }
}
