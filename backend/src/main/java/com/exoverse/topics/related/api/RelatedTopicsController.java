package com.exoverse.topics.related.api;

import com.exoverse.topics.related.api.dto.RelatedTopicsDto;
import com.exoverse.topics.related.service.RelatedTopicsService;
import com.exoverse.topics.related.service.RelatedTopicsServiceImpl;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * HTTP boundary for {@code GET /api/v1/topics/{slug}/related} (F3.3). Validates the slug and
 * {@code limit}, delegates to {@link RelatedTopicsService}, and returns a DTO envelope.
 */
@RestController
@RequestMapping("/api/v1/topics")
public class RelatedTopicsController {

    private final RelatedTopicsService relatedTopicsService;

    public RelatedTopicsController(RelatedTopicsService relatedTopicsService) {
        this.relatedTopicsService = relatedTopicsService;
    }

    /** The {@code defaultValue} literal must equal {@link RelatedTopicsServiceImpl#DEFAULT_LIMIT}. */
    @GetMapping("/{slug}/related")
    public RelatedTopicsDto related(
            @PathVariable @Pattern(regexp = "^[a-z0-9-]{1,120}$",
                    message = "must contain only lowercase letters, digits and hyphens (1 to 120 characters)")
            String slug,
            @RequestParam(name = "limit", defaultValue = "10")
            @Min(value = 1, message = "must be between 1 and 25")
            @Max(value = RelatedTopicsServiceImpl.MAX_LIMIT, message = "must be between 1 and 25") int limit) {
        return relatedTopicsService.findRelated(slug, limit);
    }
}
