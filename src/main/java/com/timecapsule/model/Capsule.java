package com.timecapsule.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "capsules")
public class Capsule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Author name is required")
    @Size(max = 100, message = "Author name must be 100 characters or less")
    @Column(nullable = false, length = 100)
    private String author;

    @NotBlank(message = "Message is required")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    @NotNull(message = "Unlock date is required")
    @Future(message = "Unlock date must be in the future")
    @Column(name = "unlock_date", nullable = false)
    private LocalDate unlockDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Capsule() {}

    public Capsule(String author, String message, LocalDate unlockDate) {
        this.author = author;
        this.message = message;
        this.unlockDate = unlockDate;
    }

    // Check if capsule is unlocked (today >= unlock date)
    public boolean isUnlocked() {
        if (this.unlockDate == null) return false;
        return !LocalDate.now().isBefore(this.unlockDate);
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDate getUnlockDate() { return unlockDate; }
    public void setUnlockDate(LocalDate unlockDate) { this.unlockDate = unlockDate; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Capsule #" + id + " by '" + author + "' | unlocks on " + unlockDate;
    }
}
