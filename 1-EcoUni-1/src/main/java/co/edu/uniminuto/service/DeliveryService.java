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
public class DeliveryService {

    private final DeliveryRepository repository;
    private final DeliveryDetailRepository details;
    private final CollectionRequestRepository requests;
    private final RequestMaterialRepository requestMaterials;
    private final CollectionPointRepository points;
    private final CompanyMaterialRepository companyMaterials;
    private final ServiceSupport support;
    private final EntityManager em;

    public DeliveryService(
            DeliveryRepository repository,
            DeliveryDetailRepository details,
            CollectionRequestRepository requests,
            RequestMaterialRepository requestMaterials,
            CollectionPointRepository points,
            CompanyMaterialRepository companyMaterials,
            ServiceSupport support,
            EntityManager em) {

        this.repository = repository;
        this.details = details;
        this.requests = requests;
        this.requestMaterials = requestMaterials;
        this.points = points;
        this.companyMaterials = companyMaterials;
        this.support = support;
        this.em = em;
    }

    private record PreparedDelivery(
        User user,
        RecyclingCompany company,
        CollectionRequest request,
        CollectionPoint point,
        List<DeliveryDetail> items,
        BigDecimal totalPoints
    ) {}

    @Transactional(readOnly = true)
    public BigDecimal preview(
            Long actorId,
            DeliveryRequest dto) {

        return prepare(actorId, dto, false).totalPoints();
    }

    public Delivery create(
            Long actorId,
            DeliveryRequest dto) {

        PreparedDelivery prepared =
            prepare(actorId, dto, true);

        Delivery delivery = new Delivery();

        delivery.setUser(prepared.user());
        delivery.setCompany(prepared.company());
        delivery.setRequest(prepared.request());
        delivery.setPoint(prepared.point());
        delivery.setNotes(dto.notes());
        delivery.setDeliveredAt(LocalDateTime.now());

        delivery = repository.save(delivery);

        for (DeliveryDetail item : prepared.items()) {

            item.setDelivery(delivery);

            details.save(item);
        }

        if (prepared.request() != null) {

            prepared.request()
                .setStatus(RequestStatus.COMPLETED);

            requests.save(prepared.request());
        }

        return delivery;
    }

    private PreparedDelivery prepare(
            Long actorId,
            DeliveryRequest dto,
            boolean lock) {

        RecyclingCompany company =
            support.ownedCompany(actorId);

        User user =
            support.requireRole(dto.userId(), "USER");

        if (lock) {
            em.lock(user, LockModeType.PESSIMISTIC_WRITE);
        }

        CollectionRequest request = null;
        CollectionPoint point = null;

        if (dto.requestId() != null) {

            request = lock
                ? em.find(
                    CollectionRequest.class,
                    dto.requestId(),
                    LockModeType.PESSIMISTIC_WRITE)
                : requests.findById(dto.requestId())
                    .orElse(null);

            if (request == null) {
                throw new ResourceNotFoundException(
                    "Solicitud no encontrada");
            }

            if (!request.getCompany().getId()
                    .equals(company.getId())
                    || !request.getUser().getId()
                        .equals(user.getId())) {

                throw new BusinessException(
                    "La solicitud no corresponde a la entrega");
            }

            if (request.getStatus() != RequestStatus.ACCEPTED) {
                throw new BusinessException(
                    "La solicitud debe estar aceptada");
            }

            point = request.getPoint();
        }

        if (dto.pointId() != null) {

            CollectionPoint selected = points
                .findByIdAndCompanyIdAndActiveTrue(
                    dto.pointId(), company.getId())
                .orElseThrow(() ->
                    new BusinessException(
                        "Punto de recolección inválido"));

            if (request != null &&
                    (point == null ||
                    !point.getId().equals(selected.getId()))) {

                throw new BusinessException(
                    "El punto no coincide con la solicitud");
            }

            point = selected;
        }

        if (request == null && point == null) {

            throw new BusinessException(
                "Debe indicar una solicitud o un punto");
        }

        if (point != null && !point.isActive()) {
            throw new BusinessException(
                "El punto de recolección está inactivo");
        }

        Set<Long> selectedMaterials = new HashSet<>();

        List<DeliveryDetail> items = new ArrayList<>();

        BigDecimal total = BigDecimal.ZERO;

        for (DeliveryItemRequest item : dto.materials()) {

            MaterialType material =
                support.material(item.materialId());

            if (!selectedMaterials.add(material.getId())) {
                throw new BusinessException(
                    "No se permiten materiales duplicados");
            }

            if (!companyMaterials
                    .existsByCompanyIdAndMaterialId(
                        company.getId(), material.getId())) {

                throw new BusinessException(
                    "Material no aceptado por la empresa");
            }

            if (request != null && !requestMaterials
                    .existsByRequestIdAndMaterialId(
                        request.getId(), material.getId())) {

                throw new BusinessException(
                    "Material no incluido en la solicitud");
            }

            if (item.weightKg() == null
                    || item.weightKg().signum() <= 0) {

                throw new BusinessException(
                    "El peso debe ser mayor a cero");
            }

            BigDecimal earnedPoints =
                item.weightKg().multiply(
                    material.getPointsPerKg());

            DeliveryDetail detail = new DeliveryDetail();

            detail.setMaterial(material);
            detail.setWeightKg(item.weightKg());
            detail.setPointsPerKg(
                material.getPointsPerKg());
            detail.setEarnedPoints(earnedPoints);

            items.add(detail);

            total = total.add(earnedPoints);
        }

        if (items.isEmpty()) {
            throw new BusinessException(
                "Debe registrar al menos un material");
        }

        return new PreparedDelivery(
            user, company, request, point, items, total);
    }

    @Transactional(readOnly = true)
    public List<Delivery> findMine(Long actorId) {

        support.requireRole(actorId, "USER");

        return repository
            .findByUserIdOrderByDeliveredAtDesc(actorId);
    }

    @Transactional(readOnly = true)
    public List<Delivery> findByCompany(Long actorId) {

        RecyclingCompany company =
            support.ownedCompany(actorId);

        return repository
            .findByCompanyIdOrderByDeliveredAtDesc(
                company.getId());
    }

    public record DeliveryMaterial(
        Long materialId,
        String materialName,
        BigDecimal weightKg,
        BigDecimal pointsPerKg,
        BigDecimal earnedPoints
    ) {}

    public record DeliverySummary(
        Long deliveryId,
        BigDecimal totalPoints,
        List<DeliveryMaterial> materials
    ) {}

    @Transactional(readOnly = true)
    public DeliverySummary findDetails(
            Long id, Long actorId) {

        User actor = support.user(actorId);

        Delivery delivery = repository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Entrega no encontrada"));

        boolean allowed =
            delivery.getUser().getId().equals(actorId)
            || delivery.getCompany().getUser()
                .getId().equals(actorId)
            || "ADMIN".equals(actor.getRole().getName());

        if (!allowed) {
            throw new ForbiddenException(
                "No puede consultar esta entrega");
        }

        List<DeliveryMaterial> items =
            details.findByDeliveryId(id)
                .stream()
                .map(d -> new DeliveryMaterial(
                    d.getMaterial().getId(),
                    d.getMaterial().getName(),
                    d.getWeightKg(),
                    d.getPointsPerKg(),
                    d.getEarnedPoints()
                ))
                .toList();

        BigDecimal total = items.stream()
            .map(DeliveryMaterial::earnedPoints)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new DeliverySummary(id, total, items);
    }

}
