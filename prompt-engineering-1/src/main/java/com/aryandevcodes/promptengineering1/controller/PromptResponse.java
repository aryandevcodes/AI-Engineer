package com.aryandevcodes.promptengineering1.controller;

import org.springframework.http.ResponseEntity;

import com.aryandevcodes.promptengineering1.service.AiService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
}
