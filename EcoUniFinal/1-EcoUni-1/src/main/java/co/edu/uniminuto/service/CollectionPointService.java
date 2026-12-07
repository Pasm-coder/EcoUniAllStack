package co.edu.uniminuto.service;

import co.edu.uniminuto.entity.*;
import co.edu.uniminuto.dao.*;
import co.edu.uniminuto.dto.*;
import co.edu.uniminuto.exception.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;
import java.util.Locale;
import java.time.LocalDateTime;
import java.nio.charset.StandardCharsets;


@Service
@Transactional
public class CollectionPointService {

    private final CollectionPointRepository repository;
    private final ServiceSupport support;

    public CollectionPointService(
            CollectionPointRepository repository,
            ServiceSupport support) {

        this.repository = repository;
        this.support = support;
    }

    public CollectionPoint create(
            Long actorId,
            CollectionPointRequest dto) {

        RecyclingCompany company =
            support.ownedCompany(actorId);

        CollectionPoint point = new CollectionPoint();

        point.setCompany(company);
        point.setActive(true);

        apply(point, dto);

        return repository.save(point);
    }

    @Transactional(readOnly = true)
    public List<CollectionPoint> findAll() {

        return repository
            .findByActiveTrueAndCompanyActiveTrueAndCompanyStatus(
                CompanyStatus.APPROVED)
            .stream()
            .filter(p -> p.getCompany().getUser().isActive())
            .toList();
    }

    @Transactional(readOnly = true)
    public CollectionPoint findById(Long id) {

        CollectionPoint point = repository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Punto de recolección no encontrado"));

        if (!point.isActive()) {
            throw new ResourceNotFoundException(
                "Punto de recolección inactivo");
        }

        support.approvedCompany(point.getCompany().getId());

        return point;
    }

    @Transactional(readOnly = true)
    public List<CollectionPoint> findByCompany(Long companyId) {

        support.approvedCompany(companyId);

        return repository.findByCompanyIdAndActiveTrue(
            companyId);
    }

    public CollectionPoint update(
            Long id,
            Long actorId,
            CollectionPointRequest dto) {

        CollectionPoint point = ownedPoint(id, actorId);

        apply(point, dto);

        return repository.save(point);
    }

    public void delete(Long id, Long actorId) {

        CollectionPoint point = ownedPoint(id, actorId);

        point.setActive(false);
        repository.save(point);
    }

    private CollectionPoint ownedPoint(
            Long id,
            Long actorId) {

        RecyclingCompany company =
            support.ownedCompany(actorId);

        return repository
            .findByIdAndCompanyIdAndActiveTrue(
                id, company.getId())
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Punto no encontrado en su empresa"));
    }

    private void apply(
            CollectionPoint point,
            CollectionPointRequest dto) {

        point.setName(dto.name());
        point.setAddress(dto.address());
        point.setLatitude(dto.latitude());
        point.setLongitude(dto.longitude());
        point.setOpeningHours(dto.openingHours());
    }

    public record NearbyPoint(
        Long id,
        Long companyId,
        String name,
        String address,
        java.math.BigDecimal latitude,
        java.math.BigDecimal longitude,
        String openingHours,
        double distanceKm
    ) {}

    @Transactional(readOnly = true)
    public List<NearbyPoint> findNearby(
            double latitude,
            double longitude,
            double radiusKm) {

        if (!Double.isFinite(latitude)
                || !Double.isFinite(longitude)
                || !Double.isFinite(radiusKm)
                || latitude < -90 || latitude > 90
                || longitude < -180 || longitude > 180
                || radiusKm <= 0 || radiusKm > 100) {

            throw new BusinessException(
                "Coordenadas o radio de búsqueda inválidos");
        }

        return findAll().stream()
            .map(p -> new NearbyPoint(
                p.getId(),
                p.getCompany().getId(),
                p.getName(),
                p.getAddress(),
                p.getLatitude(),
                p.getLongitude(),
                p.getOpeningHours(),
                distance(
                    latitude,
                    longitude,
                    p.getLatitude().doubleValue(),
                    p.getLongitude().doubleValue()
                )
            ))
            .filter(p -> p.distanceKm() <= radiusKm)
            .sorted(java.util.Comparator.comparingDouble(
                NearbyPoint::distanceKm))
            .toList();
    }

    private double distance(
            double lat1, double lon1,
            double lat2, double lon2) {

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a =
            Math.pow(Math.sin(dLat / 2), 2)
            + Math.cos(Math.toRadians(lat1))
            * Math.cos(Math.toRadians(lat2))
            * Math.pow(Math.sin(dLon / 2), 2);

        a = Math.max(0, Math.min(1, a));

        return 6371.0 * 2 * Math.atan2(
            Math.sqrt(a), Math.sqrt(1 - a));
    }

}
