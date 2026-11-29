
package co.edu.uniminuto.controller;

import co.edu.uniminuto.dto.*;
import co.edu.uniminuto.service.UserService;
import co.edu.uniminuto.security.CurrentUser;

import jakarta.validation.Valid;

import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> create(
            @Valid @RequestBody RegisterRequest dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(service.create(dto));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> findAll() {

        return ResponseEntity.ok(
            service.findAll(CurrentUser.id()));
    }

    @GetMapping("/me")
    public ResponseEntity<?> findMe() {

        Long id = CurrentUser.id();

        return ResponseEntity.ok(
            service.findById(id, id));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> findById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
            service.findById(id, CurrentUser.id()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest dto) {

        return ResponseEntity.ok(
            service.update(id, CurrentUser.id(), dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id) {

        service.delete(id, CurrentUser.id());

        return ResponseEntity.noContent().build();
    }
}
