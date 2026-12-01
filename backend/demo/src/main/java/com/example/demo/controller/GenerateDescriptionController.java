package com.example.demo.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.GenerateDescriptionRequest;
import com.example.demo.service.GeminiDescriptionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/generate-description")
public class GenerateDescriptionController {

    private final GeminiDescriptionService descriptionService;

    public GenerateDescriptionController(GeminiDescriptionService descriptionService) {
        this.descriptionService = descriptionService;
    }

    @PostMapping
    public GenerateDescriptionResponse generate(@Valid @RequestBody GenerateDescriptionRequest request) {
        return new GenerateDescriptionResponse(descriptionService.generate(request));
    }

    public record GenerateDescriptionResponse(String description) {
    }
}
