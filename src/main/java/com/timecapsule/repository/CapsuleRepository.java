package com.timecapsule.repository;

import com.timecapsule.model.Capsule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CapsuleRepository extends JpaRepository<Capsule, Long> {

    // Find capsules whose unlock date has passed
    List<Capsule> findByUnlockDateLessThanEqual(LocalDate date);

    // Get all capsules sorted by newest first
    List<Capsule> findAllByOrderByCreatedAtDesc();
}
