package com.course.app.scheduler;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class FleetHealthCheckScheduler {

    private static final Logger log = LoggerFactory.getLogger(FleetHealthCheckScheduler.class);

    private final FleetHealthCheckService fleetHealthCheckService;

    public FleetHealthCheckScheduler(FleetHealthCheckService fleetHealthCheckService) {
        this.fleetHealthCheckService = fleetHealthCheckService;
    }

    @Scheduled(fixedDelayString = "${scooter.fleet-health-check.fixed-delay}")
    @SchedulerLock(name = "fleetHealthCheckLock", lockAtLeastFor = "PT10S", lockAtMostFor = "PT2M")
    public void scheduledFleetHealthCheck() {
        long scooterCount = fleetHealthCheckService.checkFleetHealth();
        log.info("Fleet health check completed; {} scooters in fleet", scooterCount);
    }
}
