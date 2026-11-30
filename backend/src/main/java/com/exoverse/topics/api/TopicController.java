package com.exoverse.topics.api;

import com.exoverse.topics.api.dto.TopicDetailDto;
import com.exoverse.topics.service.TopicService;
import jakarta.validation.constraints.Pattern;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * HTTP only: validate the slug, call one service method, return a DTO. No business logic and no
 * repositories here (v0.3 section 5, "Layer responsibilities").
 */
@RestController
@RequestMapping("/api/v1/topics")
public class TopicController {

    private final TopicService topicService;

    public TopicController(TopicService topicService) {
        this.topicService = topicService;
    }

    @GetMapping("/{slug}")
    public TopicDetailDto getTopic(
            @PathVariable @Pattern(regexp = "^[a-z0-9-]{1,120}$",
                    message = "must contain only lowercase letters, digits and hyphens (1 to 120 characters)")
            String slug) {
        return topicService.getBySlug(slug);
    }
}
