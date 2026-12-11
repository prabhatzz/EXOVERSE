package com.exoverse.experiences.api;

import com.exoverse.experiences.api.dto.ExperienceDetailDto;
import com.exoverse.experiences.service.ExperienceService;
import jakarta.validation.constraints.Pattern;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * HTTP boundary for {@code GET /api/v1/experiences/{slug}} (F3.6): validate the slug with the same
 * rule as the topic API, call one service method, return the DTO.
 */
@RestController
@RequestMapping("/api/v1/experiences")
public class ExperienceController {

    private final ExperienceService experienceService;

    public ExperienceController(ExperienceService experienceService) {
        this.experienceService = experienceService;
    }

    @GetMapping("/{slug}")
    public ExperienceDetailDto getExperience(
            @PathVariable @Pattern(regexp = "^[a-z0-9-]{1,120}$",
                    message = "must contain only lowercase letters, digits and hyphens (1 to 120 characters)")
            String slug) {
        return experienceService.getBySlug(slug);
    }
}
