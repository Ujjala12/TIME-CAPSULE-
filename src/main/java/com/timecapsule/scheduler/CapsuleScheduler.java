package com.timecapsule.scheduler;

import com.timecapsule.model.Capsule;
import com.timecapsule.service.CapsuleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class CapsuleScheduler {

    private static final Logger log = LoggerFactory.getLogger(CapsuleScheduler.class);
    private final CapsuleService capsuleService;

    public CapsuleScheduler(CapsuleService capsuleService) {
        this.capsuleService = capsuleService;
    }

    // Runs every hour to check for newly unlocked capsules
    @Scheduled(cron = "0 0 * * * *")
    public void checkForUnlockedCapsules() {
        log.info("Checking for unlocked capsules... ({})", LocalDate.now());

        List<Capsule> unlocked = capsuleService.getUnlockedCapsules();

        if (unlocked.isEmpty()) {
            log.info("No capsules unlocked today.");
        } else {
            log.info("Found {} unlocked capsule(s)!", unlocked.size());
            unlocked.forEach(c -> log.info("  Capsule {} is now open!", c));
        }
    }
}
