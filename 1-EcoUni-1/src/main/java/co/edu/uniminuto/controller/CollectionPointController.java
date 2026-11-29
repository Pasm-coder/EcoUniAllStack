
package co.edu.uniminuto.controller;

import co.edu.uniminuto.dto.*;
import co.edu.uniminuto.entity.CollectionPoint;
import co.edu.uniminuto.service.CollectionPointService;
import co.edu.uniminuto.security.CurrentUser;

import jakarta.validation.Valid;

import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/collection-points")
public class CollectionPointController {

    private final CollectionPointService service;

    public CollectionPointController(
            CollectionPointService service) {

        this.service = service;
    }

    public record PointResponse(
        Long id,
        Long companyId,
        String name,
        String address,
        BigDecimal latitude,
        BigDecimal longitude,
        String openingHours,
        boolean active
    ) {}

    private PointResponse response(CollectionPoint p) {

        return new PointResponse(
            p.getId(),
            p.getCompany().getId(),
            p.getName(),
            p.getAddress(),
            p.getLatitude(),
            p.getLongitude(),
            p.getOpeningHours(),
            p.isActive()
        );
    }

    @PostMapping
    @PreAuthorize("hasRole('COMPANY')")
    public ResponseEntity<?> create(
            @Valid @RequestBody CollectionPointRequest dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(response(service.create(
                CurrentUser.id(), dto)));
    }

    @GetMapping
    public ResponseEntity<?> findAll() {

        return ResponseEntity.ok(
            service.findAll().stream()
                .map(this::response).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> findById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
            response(service.findById(id)));
    }

    @GetMapping("/company/{companyId}")
    public ResponseEntity<?> findByCompany(
            @PathVariable Long companyId) {

        return ResponseEntity.ok(
            service.findByCompany(companyId)
                .stream().map(this::response).toList());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('COMPANY')")
    public ResponseEntity<?> update(
            @PathVariable Long id,
            @Valid @RequestBody CollectionPointRequest dto) {

        return ResponseEntity.ok(
            response(service.update(
                id, CurrentUser.id(), dto)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('COMPANY')")
    public ResponseEntity<Void> delete(
            @PathVariable Long id) {

        service.delete(id, CurrentUser.id());

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/nearby")
    public ResponseEntity<?> findNearby(
            @RequestParam double latitude,
            @RequestParam double longitude,
            @RequestParam(defaultValue = "10")
            double radiusKm) {

        return ResponseEntity.ok(
            service.findNearby(
                latitude, longitude, radiusKm));
    }

}
