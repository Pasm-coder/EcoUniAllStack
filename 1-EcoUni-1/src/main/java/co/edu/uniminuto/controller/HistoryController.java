
package co.edu.uniminuto.controller;

import co.edu.uniminuto.service.HistoryService;
import co.edu.uniminuto.security.CurrentUser;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/history")
@PreAuthorize("hasRole('USER')")
public class HistoryController {

    private final HistoryService service;

    public HistoryController(HistoryService service) {

        this.service = service;
    }

    @GetMapping("/mine")
    public ResponseEntity<?> findMine() {

        return ResponseEntity.ok(
            service.findMine(CurrentUser.id()));
    }
}
