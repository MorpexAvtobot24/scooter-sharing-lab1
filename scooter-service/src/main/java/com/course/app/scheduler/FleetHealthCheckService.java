package com.course.app.scheduler;

import com.course.app.scooter.ScooterRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FleetHealthCheckService {

    private final ScooterRepository scooterRepository;

    public FleetHealthCheckService(ScooterRepository scooterRepository) {
        this.scooterRepository = scooterRepository;
    }

    @Transactional(readOnly = true)
    public long checkFleetHealth() {
        return scooterRepository.count();
    }
}
