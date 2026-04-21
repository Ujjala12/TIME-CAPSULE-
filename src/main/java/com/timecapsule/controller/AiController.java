package com.timecapsule.controller;

import com.timecapsule.service.AiService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/generate")
    public ResponseEntity<Map<String, String>> generateMessage(@RequestBody Map<String, String> request) {
        String prompt = request.getOrDefault("prompt", "Write a heartfelt message to my future self.");
        
        String generatedMessage = aiService.generateMessage(prompt);
        
        return ResponseEntity.ok(Map.of("message", generatedMessage));
    }
}
