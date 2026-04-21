package com.timecapsule.service;

import com.timecapsule.model.Capsule;
import com.timecapsule.repository.CapsuleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CapsuleServiceTest {

    @Mock
    private CapsuleRepository capsuleRepository;

    @InjectMocks
    private CapsuleService capsuleService;

    private Capsule futureCapsule;
    private Capsule pastCapsule;

    @BeforeEach
    void setUp() {
        futureCapsule = new Capsule("Alice", "Secret message", LocalDate.now().plusDays(30));
        futureCapsule.setId(1L);

        pastCapsule = new Capsule("Bob", "Revealed message", LocalDate.now().minusDays(5));
        pastCapsule.setId(2L);
    }

    @Test
    @DisplayName("Create capsule with future date works")
    void createCapsule_futureDate_works() {
        when(capsuleRepository.save(any(Capsule.class))).thenReturn(futureCapsule);

        Capsule result = capsuleService.createCapsule(futureCapsule);

        assertNotNull(result);
        assertEquals("Alice", result.getAuthor());
        verify(capsuleRepository, times(1)).save(futureCapsule);
    }

    @Test
    @DisplayName("Create capsule with today's date fails")
    void createCapsule_todayDate_fails() {
        Capsule todayCapsule = new Capsule("Test", "msg", LocalDate.now());
        assertThrows(IllegalArgumentException.class, () -> capsuleService.createCapsule(todayCapsule));
        verify(capsuleRepository, never()).save(any());
    }

    @Test
    @DisplayName("Create capsule with past date fails")
    void createCapsule_pastDate_fails() {
        assertThrows(IllegalArgumentException.class, () -> capsuleService.createCapsule(pastCapsule));
        verify(capsuleRepository, never()).save(any());
    }

    @Test
    @DisplayName("Create capsule with no date fails")
    void createCapsule_noDate_fails() {
        Capsule noDate = new Capsule("Test", "msg", null);
        assertThrows(IllegalArgumentException.class, () -> capsuleService.createCapsule(noDate));
    }

    @Test
    @DisplayName("Locked capsules hide their message")
    void getAllCapsules_hidesLockedMessages() {
        when(capsuleRepository.findAllByOrderByCreatedAtDesc())
                .thenReturn(Arrays.asList(futureCapsule, pastCapsule));

        List<Capsule> results = capsuleService.getAllCapsules();

        assertEquals(2, results.size());
        assertTrue(results.get(0).getMessage().contains("locked"));
        assertEquals("Revealed message", results.get(1).getMessage());
    }

    @Test
    @DisplayName("Locked capsule by ID hides message")
    void getCapsuleById_locked_hidesMessage() {
        when(capsuleRepository.findById(1L)).thenReturn(Optional.of(futureCapsule));

        Optional<Capsule> result = capsuleService.getCapsuleById(1L);

        assertTrue(result.isPresent());
        assertTrue(result.get().getMessage().contains("locked"));
    }

    @Test
    @DisplayName("Unlocked capsule by ID shows message")
    void getCapsuleById_unlocked_showsMessage() {
        when(capsuleRepository.findById(2L)).thenReturn(Optional.of(pastCapsule));

        Optional<Capsule> result = capsuleService.getCapsuleById(2L);

        assertTrue(result.isPresent());
        assertEquals("Revealed message", result.get().getMessage());
    }

    @Test
    @DisplayName("Non-existent capsule returns empty")
    void getCapsuleById_notFound_returnsEmpty() {
        when(capsuleRepository.findById(999L)).thenReturn(Optional.empty());
        assertTrue(capsuleService.getCapsuleById(999L).isEmpty());
    }

    @Test
    @DisplayName("Future capsule is locked")
    void futureCapsule_isLocked() {
        assertFalse(capsuleService.isUnlocked(futureCapsule));
    }

    @Test
    @DisplayName("Past capsule is unlocked")
    void pastCapsule_isUnlocked() {
        assertTrue(capsuleService.isUnlocked(pastCapsule));
    }

    @Test
    @DisplayName("Today's capsule is unlocked")
    void todayCapsule_isUnlocked() {
        Capsule today = new Capsule("Today", "msg", LocalDate.now());
        assertTrue(capsuleService.isUnlocked(today));
    }

    @Test
    @DisplayName("Get unlocked capsules works")
    void getUnlockedCapsules_works() {
        when(capsuleRepository.findByUnlockDateLessThanEqual(any(LocalDate.class)))
                .thenReturn(List.of(pastCapsule));

        List<Capsule> result = capsuleService.getUnlockedCapsules();

        assertEquals(1, result.size());
        assertEquals("Bob", result.get(0).getAuthor());
    }
}
