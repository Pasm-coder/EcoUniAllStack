
package co.edu.uniminuto.controller;

import co.edu.uniminuto.dto.*;
import co.edu.uniminuto.entity.CollectionRequest;
import co.edu.uniminuto.service.CollectionRequestService;
import co.edu.uniminuto.security.CurrentUser;

import jakarta.validation.Valid;

import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/collection-requests")
public class CollectionRequestController {

    private final CollectionRequestService service;

    public CollectionRequestController(
            CollectionRequestService service) {

        this.service = service;
    }

    public record RequestResponse(
        Long id,
        Long userId,
        Long companyId,
        Long pointId,
        String address,
        String notes,
        String status,
        LocalDateTime requestedAt,
        LocalDateTime scheduledAt,
        String rejectionReason
    ) {}

    private RequestResponse response(CollectionRequest r) {

        return new RequestResponse(
            r.getId(),
            r.getUser().getId(),
            r.getCompany().getId(),
            r.getPoint() == null
                ? null : r.getPoint().getId(),
            r.getAddress(),
            r.getNotes(),
            r.getStatus().name(),
            r.getRequestedAt(),
            r.getScheduledAt(),
            r.getRejectionReason()
        );
    }

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> create(
            @Valid @RequestBody CollectionRequestDto dto) {

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(response(service.create(
                CurrentUser.id(), dto)));
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> findMine() {

        return ResponseEntity.ok(
            service.findMine(CurrentUser.id())
                .stream().map(this::response).toList());
    }

    @GetMapping("/received")
    @PreAuthorize("hasRole('COMPANY')")
    public ResponseEntity<?> findReceived() {

        return ResponseEntity.ok(
            service.findReceived(CurrentUser.id())
                .stream().map(this::response).toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER','COMPANY','ADMIN')")
    public ResponseEntity<?> findById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
            response(service.findById(
                id, CurrentUser.id())));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('COMPANY')")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody RequestStatusUpdate dto) {

        return ResponseEntity.ok(
            response(service.updateStatus(
                id, CurrentUser.id(), dto)));
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Void> cancel(
            @PathVariable Long id) {

        service.cancel(id, CurrentUser.id());

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/materials")
    @PreAuthorize("hasAnyRole('USER','COMPANY','ADMIN')")
    public ResponseEntity<?> findMaterials(
            @PathVariable Long id) {

        return ResponseEntity.ok(
            service.findMaterials(id, CurrentUser.id()));
    }

}
