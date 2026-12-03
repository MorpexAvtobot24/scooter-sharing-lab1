package com.course.app.scooter;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/scooters")
public class ScooterHistoryController {

    private final ScooterHistoryService historyService;

    public ScooterHistoryController(ScooterHistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping("/{id}/history")
    @PreAuthorize("hasRole('ADMIN')")
    public List<ScooterHistoryEntry> getHistory(@PathVariable Long id) {
        return historyService.findHistory(id);
    }
}
