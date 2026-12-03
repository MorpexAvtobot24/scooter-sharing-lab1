package com.course.app.scooter;

import jakarta.validation.Valid;
import com.course.app.idempotency.IdempotencyService;
import com.course.app.web.CurrentUser;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/scooters")
public class ScooterController {

    private final ScooterService service;
    private final IdempotencyService idempotencyService;

    public ScooterController(ScooterService service, IdempotencyService idempotencyService) {
        this.service = service;
        this.idempotencyService = idempotencyService;
    }

    @GetMapping
    public ResponseEntity<List<ScooterDto>> findAll(@CurrentUser String actor) {
        return ResponseEntity.ok().header("X-Actor", actor).body(service.findAll());
    }

    @GetMapping("/{id}")
    public ScooterDto findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/{id}/diagnostics")
    public ScooterDiagnosticsDto getDiagnostics(@PathVariable Long id) {
        return service.getDiagnostics(id);
    }

    @AdminPostEndpoint
    public ResponseEntity<?> create(
            @Valid @RequestBody ScooterDto scooterDto,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String userId = authentication == null || !authentication.isAuthenticated()
                    ? "anonymous"
                    : authentication.getName();
            return idempotencyService.execute(userId, idempotencyKey, () -> createScooter(scooterDto));
        }
        return createScooter(scooterDto);
    }

    private ResponseEntity<ScooterDto> createScooter(ScooterDto scooterDto) {
        ScooterDto created = service.create(scooterDto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ScooterDto update(@PathVariable Long id, @Valid @RequestBody ScooterDto scooterDto) {
        return service.update(id, scooterDto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
