package com.timecapsule.service;

import com.timecapsule.model.Capsule;
import com.timecapsule.repository.CapsuleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class CapsuleService {

    private static final Logger log = LoggerFactory.getLogger(CapsuleService.class);
    private final CapsuleRepository capsuleRepository;

    public CapsuleService(CapsuleRepository capsuleRepository) {
        this.capsuleRepository = capsuleRepository;
    }

    // Create and save a new capsule
    public Capsule createCapsule(Capsule capsule) {
        if (capsule.getUnlockDate() == null) {
            throw new IllegalArgumentException("Unlock date is required.");
        }
        if (!capsule.getUnlockDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Unlock date must be a future date.");
        }

        Capsule saved = capsuleRepository.save(capsule);
        log.info("New capsule created! ID={}, Author='{}'", saved.getId(), saved.getAuthor());
        return saved;
    }

    // Get all capsules (hides message if locked) — for API
    public List<Capsule> getAllCapsules() {
        List<Capsule> capsules = capsuleRepository.findAllByOrderByCreatedAtDesc();
        capsules.forEach(this::hideMessageIfLocked);
        return capsules;
    }

    // Get one capsule by ID (hides message if locked) — for API
    public Optional<Capsule> getCapsuleById(Long id) {
        Optional<Capsule> capsule = capsuleRepository.findById(id);
        capsule.ifPresent(this::hideMessageIfLocked);
        return capsule;
    }

    // Get all capsules (does NOT hide message) — for web page
    public List<Capsule> getAllCapsulesForWebPage() {
        return capsuleRepository.findAllByOrderByCreatedAtDesc();
    }

    // Get capsules that are already unlocked — for scheduler
    public List<Capsule> getUnlockedCapsules() {
        return capsuleRepository.findByUnlockDateLessThanEqual(LocalDate.now());
    }

    public boolean isUnlocked(Capsule capsule) {
        return capsule.isUnlocked();
    }

    // Replace real message with lock text if capsule is still locked
    private void hideMessageIfLocked(Capsule capsule) {
        if (!capsule.isUnlocked()) {
            capsule.setMessage("This message is locked until " + capsule.getUnlockDate());
        }
    }
}
