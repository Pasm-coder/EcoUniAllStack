
package co.edu.uniminuto.controller;

import co.edu.uniminuto.dto.*;
import co.edu.uniminuto.entity.RecyclingCompany;
import co.edu.uniminuto.service.RecyclingCompanyService;
import co.edu.uniminuto.security.CurrentUser;

import jakarta.validation.Valid;

import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/companies")
public class RecyclingCompanyController {

    private final RecyclingCompanyService service;

    public RecyclingCompanyController(
            RecyclingCompanyService service) {

        this.service = service;
    }

    public record CompanyResponse(
        Long id,
        String businessName,
        String nit,
        String address,
        java.math.BigDecimal latitude,
        java.math.BigDecimal longitude,
        String phone,
        String contactEmail,
        String status,
        boolean active,
        LocalDateTime validatedAt
    ) {}

    private CompanyResponse response(RecyclingCompany c) {

        return new CompanyResponse(
            c.getId(),
            c.getBusinessName(),
            c.getNit(),
            c.getAddress(),
            c.getLatitude(),
            c.getLongitude(),
            c.getPhone(),
            c.getContactEmail(),
            c.getStatus().name(),
            c.isActive(),
            c.getValidatedAt()
        );
    }

    @PostMapping
    public ResponseEntity<?> create(
            @Valid @RequestBody CompanyRequest dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(response(service.create(dto)));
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

    @GetMapping("/material/{materialId}")
    public ResponseEntity<?> findByMaterial(
            @PathVariable Long materialId) {

        return ResponseEntity.ok(
            service.findByMaterial(materialId)
                .stream().map(this::response).toList());
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> findPending() {

        return ResponseEntity.ok(
            service.findPending(CurrentUser.id())
                .stream().map(this::response).toList());
    }

    @PatchMapping("/{id}/validation")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> validate(
            @PathVariable Long id,
            @Valid @RequestBody CompanyValidationRequest dto) {

        return ResponseEntity.ok(
            response(service.validate(
                id, CurrentUser.id(), dto)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('COMPANY','ADMIN')")
    public ResponseEntity<?> update(
            @PathVariable Long id,
            @Valid @RequestBody CompanyUpdateRequest dto) {

        return ResponseEntity.ok(
            response(service.update(
                id, CurrentUser.id(), dto)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('COMPANY','ADMIN')")
    public ResponseEntity<Void> delete(
            @PathVariable Long id) {

        service.delete(id, CurrentUser.id());

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('COMPANY')")
    public ResponseEntity<?> findMine() {

        return ResponseEntity.ok(
            response(service.findMine(CurrentUser.id())));
    }

    @GetMapping("/{id}/materials")
    public ResponseEntity<?> findMaterials(
            @PathVariable Long id) {

        return ResponseEntity.ok(
            service.findMaterials(id));
    }

}
