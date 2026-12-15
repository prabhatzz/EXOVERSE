package com.exoverse.topics.explore.api;

import com.exoverse.topics.explore.service.TopicListService;
import com.exoverse.topics.search.api.dto.TopicSearchPageDto;
import com.exoverse.topics.search.service.TopicSearchServiceImpl;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * HTTP boundary for {@code GET /api/v1/topics?category=&page=&size=} (M4, Blueprint v0.3 section 7):
 * the published topics for the Explore page, optionally in one collection. Validates parameters and
 * delegates to {@link TopicListService}. The evidence filter and sort parameter of the Blueprint's
 * table are not implemented yet; unknown parameters are ignored.
 */
@RestController
@RequestMapping("/api/v1/topics")
public class TopicListController {

    private final TopicListService topicListService;

    public TopicListController(TopicListService topicListService) {
        this.topicListService = topicListService;
    }

    @GetMapping
    public TopicSearchPageDto list(
            @RequestParam(name = "category", required = false)
            @Pattern(regexp = "^[a-z0-9-]{1,120}$",
                    message = "must contain only lowercase letters, digits and hyphens (1 to 120 characters)")
            @Nullable String category,
            @RequestParam(name = "page", defaultValue = "0")
            @Min(value = 0, message = "must be greater than or equal to 0") int page,
            @RequestParam(name = "size", defaultValue = "20")
            @Min(value = 1, message = "must be between 1 and 50")
            @Max(value = TopicSearchServiceImpl.MAX_PAGE_SIZE, message = "must be between 1 and 50") int size) {
        return topicListService.list(category, page, size);
    }
}
