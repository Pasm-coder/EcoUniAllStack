
package co.edu.uniminuto.controller;

import co.edu.uniminuto.dto.*;
import co.edu.uniminuto.entity.Delivery;
import co.edu.uniminuto.service.DeliveryService;
import co.edu.uniminuto.security.CurrentUser;

import jakarta.validation.Valid;

import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {

    private final DeliveryService service;

    public DeliveryController(DeliveryService service) {

        this.service = service;
    }

    public record DeliveryResponse(
        Long id,
        Long userId,
        Long companyId,
        Long requestId,
        Long pointId,
        LocalDateTime deliveredAt,
        String notes
    ) {}

    private DeliveryResponse response(Delivery d) {

        return new DeliveryResponse(
            d.getId(),
            d.getUser().getId(),
            d.getCompany().getId(),
            d.getRequest() == null
                ? null : d.getRequest().getId(),
            d.getPoint() == null
                ? null : d.getPoint().getId(),
            d.getDeliveredAt(),
            d.getNotes()
        );
    }

    @PostMapping("/preview")
    @PreAuthorize("hasRole('COMPANY')")
    public ResponseEntity<?> preview(
            @Valid @RequestBody DeliveryRequest dto) {

        return ResponseEntity.ok(
            Map.of(
                "estimatedPoints",
                service.preview(CurrentUser.id(), dto)
            )
        );
    }

    @PostMapping
    @PreAuthorize("hasRole('COMPANY')")
    public ResponseEntity<?> create(
            @Valid @RequestBody DeliveryRequest dto) {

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

    @GetMapping("/company")
    @PreAuthorize("hasRole('COMPANY')")
    public ResponseEntity<?> findByCompany() {

        return ResponseEntity.ok(
            service.findByCompany(CurrentUser.id())
                .stream().map(this::response).toList());
    }

    @GetMapping("/{id}/details")
    @PreAuthorize("hasAnyRole('USER','COMPANY','ADMIN')")
    public ResponseEntity<?> findDetails(
            @PathVariable Long id) {

        return ResponseEntity.ok(
            service.findDetails(id, CurrentUser.id()));
    }

}
