package com.timecapsule.controller;

import com.timecapsule.model.Capsule;
import com.timecapsule.service.CapsuleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
public class CapsuleController {

    private final CapsuleService capsuleService;

    public CapsuleController(CapsuleService capsuleService) {
        this.capsuleService = capsuleService;
    }

    // ==================== WEB ROUTES ====================

    // Home page — show create capsule form
    @GetMapping("/")
    public String showHomePage(Model model) {
        model.addAttribute("capsule", new Capsule());
        model.addAttribute("minDate", LocalDate.now().plusDays(1));
        return "index";
    }

    // Handle form submission — create a capsule
    @PostMapping("/capsules")
    public String createCapsule(@Valid @ModelAttribute("capsule") Capsule capsule,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("minDate", LocalDate.now().plusDays(1));
            return "index";
        }

        try {
            capsuleService.createCapsule(capsule);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Your time capsule has been sealed! It will unlock on " + capsule.getUnlockDate());
        } catch (IllegalArgumentException e) {
            bindingResult.rejectValue("unlockDate", "error.capsule", e.getMessage());
            model.addAttribute("minDate", LocalDate.now().plusDays(1));
            return "index";
        }

        return "redirect:/capsules";
    }

    // Show all capsules page
    @GetMapping("/capsules")
    public String showCapsulesPage(Model model) {
        model.addAttribute("capsules", capsuleService.getAllCapsulesForWebPage());
        model.addAttribute("now", LocalDate.now());
        return "capsules";
    }

    // ==================== REST API ====================

    // API: Create capsule
    @PostMapping("/api/capsules")
    @ResponseBody
    public ResponseEntity<?> apiCreateCapsule(@Valid @RequestBody Capsule capsule) {
        try {
            Capsule saved = capsuleService.createCapsule(capsule);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // API: Get all capsules
    @GetMapping("/api/capsules")
    @ResponseBody
    public ResponseEntity<List<Capsule>> apiGetAllCapsules() {
        return ResponseEntity.ok(capsuleService.getAllCapsules());
    }

    // API: Get one capsule by ID
    @GetMapping("/api/capsules/{id}")
    @ResponseBody
    public ResponseEntity<?> apiGetOneCapsule(@PathVariable Long id) {
        Optional<Capsule> capsule = capsuleService.getCapsuleById(id);

        if (capsule.isPresent()) {
            return ResponseEntity.ok(capsule.get());
        }

        Map<String, String> error = new HashMap<>();
        error.put("error", "Capsule not found with id: " + id);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }
}
