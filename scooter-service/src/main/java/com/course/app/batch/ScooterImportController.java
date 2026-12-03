package com.course.app.batch;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class ScooterImportController {

    private final ScooterImportService importService;

    public ScooterImportController(ScooterImportService importService) {
        this.importService = importService;
    }

    @PostMapping("/api/imports/scooters")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ScooterImportSubmission> importScooters(
            @RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "false") boolean force) {
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(importService.submit(file, force));
    }

    @GetMapping("/api/imports/scooters/{executionId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ScooterImportStatus> getImportStatus(@PathVariable long executionId) {
        ScooterImportStatus status = importService.findStatus(executionId);
        return status == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(status);
    }
}
