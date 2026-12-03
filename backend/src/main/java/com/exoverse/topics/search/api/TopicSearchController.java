package com.exoverse.topics.search.api;

import com.exoverse.topics.search.api.dto.TopicSearchPageDto;
import com.exoverse.topics.search.service.SearchQueryNormalizer;
import com.exoverse.topics.search.service.TopicSearchService;
import com.exoverse.topics.search.service.TopicSearchServiceImpl;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * HTTP boundary for {@code GET /api/v1/topics/search} (F3.2). Validates parameters, trims {@code q},
 * delegates to {@link TopicSearchService}, and returns a DTO page envelope.
 */
@RestController
@RequestMapping("/api/v1/topics")
public class TopicSearchController {

    private final TopicSearchService topicSearchService;

    public TopicSearchController(TopicSearchService topicSearchService) {
        this.topicSearchService = topicSearchService;
    }

    @GetMapping("/search")
    public TopicSearchPageDto search(
            @RequestParam(name = "q", required = false) @ValidSearchQuery @Nullable String q,
            @RequestParam(name = "page", defaultValue = "0")
            @Min(value = 0, message = "must be greater than or equal to 0") int page,
            @RequestParam(name = "size", defaultValue = "20")
            @Min(value = 1, message = "must be between 1 and 50")
            @Max(value = TopicSearchServiceImpl.MAX_PAGE_SIZE, message = "must be between 1 and 50") int size) {
        return topicSearchService.search(SearchQueryNormalizer.normalize(q), page, size);
    }
}
