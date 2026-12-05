package com.aryandevcodes.promptengineering3.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.aryandevcodes.promptengineering3.entity.FeedbackAnalysis;
import com.aryandevcodes.promptengineering3.service.AiService;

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

    @GetMapping("/analyze-feedback")
    public ResponseEntity<String> analyzeFeedback(@RequestParam String feedback) {
        return ResponseEntity.ok().body(service.analysis(feedback).toString());
    }

    @PostMapping("/analyze-feedback")
    public ResponseEntity<FeedbackAnalysis> analyzeFeedback(@RequestBody FeedbackRequest request) {
        return ResponseEntity.ok(service.analysis(request.feedback()));
    }
}