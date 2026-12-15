package com.exoverse.topics.graph.api;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.exoverse.common.api.GlobalExceptionHandler;
import com.exoverse.common.config.CorsProperties;
import com.exoverse.common.config.WebConfig;
import com.exoverse.topics.graph.api.dto.GraphDto;
import com.exoverse.topics.graph.api.dto.GraphEdgeDto;
import com.exoverse.topics.graph.api.dto.GraphNodeDto;
import com.exoverse.topics.graph.service.GraphService;
import com.exoverse.topics.service.TopicNotFoundException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * HTTP contract of {@code GET /api/v1/graph/{slug}}. Sample values are synthetic test fixtures, not
 * approved scientific data.
 */
@WebMvcTest(controllers = GraphController.class)
@Import({GlobalExceptionHandler.class, WebConfig.class})
@EnableConfigurationProperties(CorsProperties.class)
@TestPropertySource(properties = {
        "spring.mvc.problemdetails.enabled=true",
        "exoverse.cors.allowed-origins=http://localhost:5173"
})
class GraphControllerTest {

    private static final String URL = "/api/v1/graph/synthetic-a";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GraphService service;

    private static GraphDto sample() {
        return new GraphDto("synthetic-a",
                List.of(new GraphNodeDto("synthetic-a", "Synthetic A", "syn-cat"),
                        new GraphNodeDto("synthetic-b", "Synthetic B", "syn-other")),
                List.of(new GraphEdgeDto("synthetic-b", "synthetic-a", "SYN_TYPE", "Synthetic explanation.")),
                true);
    }

    private static GraphDto rootOnly() {
        return new GraphDto("synthetic-a", List.of(new GraphNodeDto("synthetic-a", "Synthetic A", "syn-cat")),
                List.of(), false);
    }

    @Test
    void returnsTheDocumentedShapeWithDepthOneAndLimitTwentyFiveByDefault() throws Exception {
        when(service.expand("synthetic-a", 1, 25)).thenReturn(sample());

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.center").value("synthetic-a"))
                .andExpect(jsonPath("$.truncated").value(true))
                .andExpect(jsonPath("$.nodes", hasSize(2)))
                .andExpect(jsonPath("$.nodes[0].slug").value("synthetic-a"))
                .andExpect(jsonPath("$.nodes[0].name").value("Synthetic A"))
                .andExpect(jsonPath("$.nodes[0].category").value("syn-cat"))
                .andExpect(jsonPath("$.nodes[1].category").value("syn-other"))
                .andExpect(jsonPath("$.edges", hasSize(1)))
                .andExpect(jsonPath("$.edges[0].from").value("synthetic-b"))
                .andExpect(jsonPath("$.edges[0].to").value("synthetic-a"))
                .andExpect(jsonPath("$.edges[0].type").value("SYN_TYPE"))
                .andExpect(jsonPath("$.edges[0].explanation").value("Synthetic explanation."))
                // documented contract only: no database ids, no extra fields
                .andExpect(jsonPath("$.id").doesNotExist())
                .andExpect(jsonPath("$.depth").doesNotExist())
                .andExpect(jsonPath("$.nodes[0].id").doesNotExist())
                .andExpect(jsonPath("$.nodes[0].depth").doesNotExist())
                .andExpect(jsonPath("$.edges[0].id").doesNotExist())
                .andExpect(jsonPath("$.edges[0].relationshipId").doesNotExist())
                .andExpect(jsonPath("$.edges[0].label").doesNotExist())
                .andExpect(jsonPath("$.edges[0].source").doesNotExist());
        verify(service).expand("synthetic-a", 1, 25);
    }

    @Test
    void aTopicWithNoVisibleRelationshipsReturns200WithTheRootAndNoEdges() throws Exception {
        when(service.expand("synthetic-a", 1, 25)).thenReturn(rootOnly());

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nodes", hasSize(1)))
                .andExpect(jsonPath("$.edges", hasSize(0)))
                .andExpect(jsonPath("$.truncated").value(false));
    }

    @ParameterizedTest
    @ValueSource(strings = {"1", "2"})
    void acceptsDepthsInsideTheBounds(String depth) throws Exception {
        when(service.expand("synthetic-a", Integer.parseInt(depth), 25)).thenReturn(rootOnly());

        mockMvc.perform(get(URL).param("depth", depth)).andExpect(status().isOk());

        verify(service).expand("synthetic-a", Integer.parseInt(depth), 25);
    }

    @ParameterizedTest
    @ValueSource(strings = {"1", "12", "25"})
    void acceptsLimitsInsideTheBounds(String limit) throws Exception {
        when(service.expand("synthetic-a", 2, Integer.parseInt(limit))).thenReturn(rootOnly());

        mockMvc.perform(get(URL).param("depth", "2").param("limit", limit)).andExpect(status().isOk());

        verify(service).expand("synthetic-a", 2, Integer.parseInt(limit));
    }

    @Test
    void emptyParametersFallBackToTheDefaults() throws Exception {
        when(service.expand("synthetic-a", 1, 25)).thenReturn(rootOnly());

        mockMvc.perform(get(URL).param("depth", "").param("limit", "")).andExpect(status().isOk());

        verify(service).expand("synthetic-a", 1, 25);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "3", "1000"})
    void outOfBoundsDepthReturns400ValidationProblemDetail(String depth) throws Exception {
        mockMvc.perform(get(URL).param("depth", depth))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:validation-failed"))
                .andExpect(jsonPath("$.errors[0].field").value("depth"));
        verifyNoInteractions(service);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "26", "1000"})
    void outOfBoundsLimitReturns400ValidationProblemDetail(String limit) throws Exception {
        mockMvc.perform(get(URL).param("limit", limit))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:validation-failed"))
                .andExpect(jsonPath("$.errors[0].field").value("limit"));
        verifyNoInteractions(service);
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "1.5", "99999999999"})
    void nonIntegerDepthOrLimitReturns400(String value) throws Exception {
        mockMvc.perform(get(URL).param("depth", value))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        mockMvc.perform(get(URL).param("limit", value))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        verifyNoInteractions(service);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Upper-Case", "has_underscore", "has.dot"})
    void invalidSlugReturns400(String slug) throws Exception {
        mockMvc.perform(get("/api/v1/graph/" + slug))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors[0].field").value("slug"));
        verify(service, never()).expand(anyString(), anyInt(), anyInt());
    }

    @Test
    void aSlugLongerThan120CharactersReturns400() throws Exception {
        mockMvc.perform(get("/api/v1/graph/" + "a".repeat(121)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("slug"));
        verifyNoInteractions(service);
    }

    @Test
    void aMissingOrUnpublishedRootReturns404TopicNotFound() throws Exception {
        when(service.expand("no-such-topic", 1, 25)).thenThrow(new TopicNotFoundException("no-such-topic"));

        mockMvc.perform(get("/api/v1/graph/no-such-topic"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:topic-not-found"));
    }

    @Test
    void anUnexpectedFailureReturnsAGeneric500() throws Exception {
        when(service.expand("synthetic-a", 1, 25)).thenThrow(new IllegalStateException("secret detail"));

        mockMvc.perform(get(URL))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:internal-error"))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("secret detail"))));
    }

    @Test
    void onlyGetIsSupported() throws Exception {
        mockMvc.perform(post(URL)).andExpect(status().isMethodNotAllowed());
        verifyNoInteractions(service);
    }
}
