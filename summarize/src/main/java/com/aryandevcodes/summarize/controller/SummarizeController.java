package com.aryandevcodes.summarize.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aryandevcodes.summarize.service.SummarizeService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api/summarize")
public class SummarizeController {
    private final SummarizeService summarizeService;

    public SummarizeController(SummarizeService summarizeService) {
        this.summarizeService = summarizeService;
    }

    @GetMapping
    public ResponseEntity<String> getSummarize(@RequestParam String request) {
        return ResponseEntity.ok(summarizeService.summarize(request));
    }
    

}
