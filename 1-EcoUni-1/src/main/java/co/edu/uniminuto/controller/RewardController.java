
package co.edu.uniminuto.controller;

import co.edu.uniminuto.dto.RewardRequest;
import co.edu.uniminuto.service.RewardService;
import co.edu.uniminuto.security.CurrentUser;

import jakarta.validation.Valid;

import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rewards")
public class RewardController {

    private final RewardService service;

    public RewardController(
            RewardService service) {

        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> create(
            @Valid @RequestBody RewardRequest dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(service.create(CurrentUser.id(), dto));
    }

    @GetMapping
    public ResponseEntity<?> findPublic() {

        return ResponseEntity.ok(
            service.findPublic());
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> findAll() {

        return ResponseEntity.ok(
            service.findAll(CurrentUser.id()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> findById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
            service.findById(id, CurrentUser.id()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> update(
            @PathVariable Long id,
            @Valid @RequestBody RewardRequest dto) {

        return ResponseEntity.ok(
            service.update(
                id, CurrentUser.id(), dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(
            @PathVariable Long id) {

        service.delete(id, CurrentUser.id());

        return ResponseEntity.noContent().build();
    }

    
}
