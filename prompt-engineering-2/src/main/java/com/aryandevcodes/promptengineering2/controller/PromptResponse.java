package com.aryandevcodes.promptengineering2.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.aryandevcodes.promptengineering2.service.AiService;

@RestController
public class PromptResponse {
    private final AiService service;

    public PromptResponse(AiService service) {
        this.service = service;
    }

    @GetMapping("/ask")
    public ResponseEntity<String> response(@RequestParam String query) {
        return ResponseEntity.ok().body(service.ask(query));
    }

    @GetMapping("/generate-questions")
    public ResponseEntity<String> generateQuestions(
            @RequestParam String technology,
            @RequestParam String experienceLevel,
            @RequestParam int count) {
        return ResponseEntity.ok()
                .body(service.generateQuestions(technology, experienceLevel, count));

    }
}