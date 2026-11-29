
package co.edu.uniminuto.controller;

import co.edu.uniminuto.dto.RedemptionRequest;
import co.edu.uniminuto.entity.Redemption;
import co.edu.uniminuto.service.RedemptionService;
import co.edu.uniminuto.security.CurrentUser;

import jakarta.validation.Valid;

import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/redemptions")
@PreAuthorize("hasRole('USER')")
public class RedemptionController {

    private final RedemptionService service;

    public RedemptionController(
            RedemptionService service) {

        this.service = service;
    }

    public record RedemptionResponse(
        Long id,
        Long userId,
        Long rewardId,
        Integer spentPoints,
        LocalDateTime redeemedAt
    ) {}

    private RedemptionResponse response(Redemption r) {

        return new RedemptionResponse(
            r.getId(),
            r.getUser().getId(),
            r.getReward().getId(),
            r.getSpentPoints(),
            r.getRedeemedAt()
        );
    }

    @PostMapping
    public ResponseEntity<?> redeem(
            @Valid @RequestBody RedemptionRequest dto) {

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(response(service.redeem(
                CurrentUser.id(), dto)));
    }

    @GetMapping("/mine")
    public ResponseEntity<?> findMine() {

        return ResponseEntity.ok(
            service.findMine(CurrentUser.id())
                .stream().map(this::response).toList());
    }

    @GetMapping("/balance")
    public ResponseEntity<?> balance() {

        return ResponseEntity.ok(
            Map.of(
                "balance",
                service.balance(CurrentUser.id())
            )
        );
    }
}
