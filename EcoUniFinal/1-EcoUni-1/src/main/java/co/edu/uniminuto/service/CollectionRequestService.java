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
public class CollectionRequestService {

    private final CollectionRequestRepository repository;
    private final RequestMaterialRepository requestMaterials;
    private final CompanyMaterialRepository companyMaterials;
    private final CollectionPointRepository points;
    private final ServiceSupport support;
    private final EntityManager em;

    public CollectionRequestService(
            CollectionRequestRepository repository,
            RequestMaterialRepository requestMaterials,
            CompanyMaterialRepository companyMaterials,
            CollectionPointRepository points,
            ServiceSupport support,
            EntityManager em) {

        this.repository = repository;
        this.requestMaterials = requestMaterials;
        this.companyMaterials = companyMaterials;
        this.points = points;
        this.support = support;
        this.em = em;
    }

    public CollectionRequest create(
            Long actorId,
            CollectionRequestDto dto) {

        User user = support.requireRole(actorId, "USER");

        RecyclingCompany company =
            support.approvedCompany(dto.companyId());

        CollectionRequest request = new CollectionRequest();

        request.setUser(user);
        request.setCompany(company);
        request.setAddress(dto.address());
        request.setNotes(dto.notes());
        request.setStatus(RequestStatus.PENDING);
        request.setRequestedAt(LocalDateTime.now());

        if (dto.pointId() != null) {

            CollectionPoint point = points
                .findByIdAndCompanyIdAndActiveTrue(
                    dto.pointId(), company.getId())
                .orElseThrow(() ->
                    new BusinessException(
                        "El punto no pertenece a la empresa"));

            request.setPoint(point);
        }

        Set<Long> selected = new HashSet<>();

        for (RequestMaterialDto item : dto.materials()) {

            support.material(item.materialId());

            if (!selected.add(item.materialId())) {
                throw new BusinessException(
                    "No se permiten materiales duplicados");
            }

            if (!companyMaterials
                    .existsByCompanyIdAndMaterialId(
                        company.getId(), item.materialId())) {

                throw new BusinessException(
                    "La empresa no recibe este material");
            }
        }

        request = repository.save(request);

        for (RequestMaterialDto item : dto.materials()) {

            RequestMaterial detail = new RequestMaterial();

            detail.setRequest(request);
            detail.setMaterial(
                support.material(item.materialId()));

            detail.setEstimatedQuantity(
                item.estimatedQuantity());

            requestMaterials.save(detail);
        }

        return request;
    }

    @Transactional(readOnly = true)
    public List<CollectionRequest> findMine(Long actorId) {

        support.requireRole(actorId, "USER");

        return repository
            .findByUserIdOrderByRequestedAtDesc(actorId);
    }

    @Transactional(readOnly = true)
    public List<CollectionRequest> findReceived(Long actorId) {

        RecyclingCompany company =
            support.ownedCompany(actorId);

        return repository
            .findByCompanyIdOrderByRequestedAtDesc(
                company.getId());
    }

    @Transactional(readOnly = true)
    public CollectionRequest findById(Long id, Long actorId) {

        User actor = support.user(actorId);

        CollectionRequest request = repository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Solicitud no encontrada"));

        boolean allowed =
            request.getUser().getId().equals(actorId)
            || request.getCompany().getUser().getId()
                .equals(actorId)
            || "ADMIN".equals(actor.getRole().getName());

        if (!allowed) {
            throw new ForbiddenException(
                "No puede consultar esta solicitud");
        }

        return request;
    }

    public CollectionRequest updateStatus(
            Long id,
            Long actorId,
            RequestStatusUpdate dto) {

        RecyclingCompany company =
            support.ownedCompany(actorId);

        CollectionRequest request = lockRequest(id);

        if (!request.getCompany().getId()
                .equals(company.getId())) {

            throw new ForbiddenException(
                "La solicitud no pertenece a su empresa");
        }

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new BusinessException(
                "La solicitud ya fue gestionada");
        }

        if (dto.status() == RequestStatus.ACCEPTED) {

            if (dto.scheduledAt() == null
                    || !dto.scheduledAt()
                        .isAfter(LocalDateTime.now())) {

                throw new BusinessException(
                    "Debe indicar una fecha futura");
            }

            request.setScheduledAt(dto.scheduledAt());
            request.setRejectionReason(null);

        } else if (dto.status() == RequestStatus.REJECTED) {

            if (dto.rejectionReason() == null
                    || dto.rejectionReason().isBlank()) {

                throw new BusinessException(
                    "Debe indicar el motivo del rechazo");
            }

            request.setRejectionReason(
                dto.rejectionReason());

            request.setScheduledAt(null);

        } else {

            throw new BusinessException(
                "Estado de solicitud no permitido");
        }

        request.setStatus(dto.status());

        return repository.save(request);
    }

    public void cancel(Long id, Long actorId) {

        support.requireRole(actorId, "USER");

        CollectionRequest request = lockRequest(id);

        if (!request.getUser().getId().equals(actorId)) {
            throw new ForbiddenException(
                "No puede cancelar esta solicitud");
        }

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new BusinessException(
                "Solo puede cancelar solicitudes pendientes");
        }

        request.setStatus(RequestStatus.CANCELLED);

        repository.save(request);
    }

    private CollectionRequest lockRequest(Long id) {

        CollectionRequest request = em.find(
            CollectionRequest.class,
            id,
            LockModeType.PESSIMISTIC_WRITE
        );

        if (request == null) {
            throw new ResourceNotFoundException(
                "Solicitud no encontrada");
        }

        return request;
    }

    public record MaterialDetail(
        Long materialId,
        String materialName,
        BigDecimal estimatedQuantity
    ) {}

    @Transactional(readOnly = true)
    public List<MaterialDetail> findMaterials(
            Long id, Long actorId) {

        findById(id, actorId);

        return requestMaterials.findByRequestId(id)
            .stream()
            .map(m -> new MaterialDetail(
                m.getMaterial().getId(),
                m.getMaterial().getName(),
                m.getEstimatedQuantity()
            ))
            .toList();
    }

}
