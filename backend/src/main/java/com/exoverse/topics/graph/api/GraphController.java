package com.exoverse.topics.graph.api;

import com.exoverse.topics.graph.api.dto.GraphDto;
import com.exoverse.topics.graph.service.GraphService;
import com.exoverse.topics.graph.service.GraphServiceImpl;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * HTTP boundary for {@code GET /api/v1/graph/{slug}?depth=&limit=} (M4, Blueprint v0.3 section 7).
 * Validates the slug, {@code depth} (1 to 2, default 1) and {@code limit} (1 to 25, default 25),
 * then delegates to {@link GraphService}. An empty parameter falls back to its default.
 */
@RestController
@RequestMapping("/api/v1/graph")
public class GraphController {

    private final GraphService graphService;

    public GraphController(GraphService graphService) {
        this.graphService = graphService;
    }

    /**
     * The {@code defaultValue} literals must equal {@link GraphServiceImpl#DEFAULT_DEPTH} and
     * {@link GraphServiceImpl#DEFAULT_LIMIT}.
     */
    @GetMapping("/{slug}")
    public GraphDto graph(
            @PathVariable @Pattern(regexp = "^[a-z0-9-]{1,120}$",
                    message = "must contain only lowercase letters, digits and hyphens (1 to 120 characters)")
            String slug,
            @RequestParam(name = "depth", defaultValue = "1")
            @Min(value = 1, message = "must be between 1 and 2")
            @Max(value = GraphServiceImpl.MAX_DEPTH, message = "must be between 1 and 2") int depth,
            @RequestParam(name = "limit", defaultValue = "25")
            @Min(value = 1, message = "must be between 1 and 25")
            @Max(value = GraphServiceImpl.MAX_LIMIT, message = "must be between 1 and 25") int limit) {
        return graphService.expand(slug, depth, limit);
    }
}
