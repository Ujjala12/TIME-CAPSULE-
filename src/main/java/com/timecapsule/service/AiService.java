package com.timecapsule.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

@Service
public class AiService {

    private static final Logger log = LoggerFactory.getLogger(AiService.class);
    private final Random random = new Random();

    // In a real app, this would use Spring AI or WebClient to call Gemini/OpenAI
    // For now, we simulate an AI response so the app works without an API key!
    public String generateMessage(String userPrompt) {
        log.info("AI starting to generate message for prompt: {}", userPrompt);

        // Simulate network delay for the AI "thinking"
        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        List<String> mockResponses = List.of(
            "Dear Future Me,\n\nI hope you still remember the dreams we had today when writing this. We wanted to achieve so much. Remember to stay true to yourself and never stop exploring! " + userPrompt,
            "Hello from the past!\n\nAs I write this, my biggest hope is that you found happiness and success. Look back at this moment knowing we tried our best. Here are some thoughts on: " + userPrompt,
            "Wow, you finally opened it!\n\nI hope life is treating you well. This capsule was sealed with love. Keep chasing those goals! P.S. I hope you figured out " + userPrompt
        );

        String chosen = mockResponses.get(random.nextInt(mockResponses.size()));
        log.info("AI generation complete.");
        return chosen;
    }
}
