package com.exoverse.topics.related.api;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.exoverse.common.api.GlobalExceptionHandler;
import com.exoverse.common.config.CorsProperties;
import com.exoverse.common.config.WebConfig;
import com.exoverse.topics.related.api.dto.RelatedSourceDto;
import com.exoverse.topics.related.api.dto.RelatedTopicDto;
import com.exoverse.topics.related.api.dto.RelatedTopicsDto;
import com.exoverse.topics.related.service.RelatedTopicsService;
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
 * HTTP contract of {@code GET /api/v1/topics/{slug}/related}. Sample values are synthetic test
 * fixtures, not approved scientific data.
 */
@WebMvcTest(controllers = RelatedTopicsController.class)
@Import({GlobalExceptionHandler.class, WebConfig.class})
@EnableConfigurationProperties(CorsProperties.class)
@TestPropertySource(properties = {
        "spring.mvc.problemdetails.enabled=true",
        "exoverse.cors.allowed-origins=http://localhost:5173"
})
class RelatedTopicsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RelatedTopicsService service;

    private static RelatedTopicDto sample() {
        return new RelatedTopicDto("synthetic-b", "Synthetic B", "SYN_TYPE", "synthetic label",
                "Synthetic explanation.",
                new RelatedSourceDto("Synthetic 2000", "Synthetic title", "10.9999/synthetic", null, null));
    }

    @Test
    void returnsTheEnvelopeWithTheDefaultLimitOfTen() throws Exception {
        when(service.findRelated("synthetic-a", 10)).thenReturn(new RelatedTopicsDto(List.of(sample())));

        mockMvc.perform(get("/api/v1/topics/synthetic-a/related"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].slug").value("synthetic-b"))
                .andExpect(jsonPath("$.items[0].name").value("Synthetic B"))
                .andExpect(jsonPath("$.items[0].relationshipType").value("SYN_TYPE"))
                .andExpect(jsonPath("$.items[0].relationshipLabel").value("synthetic label"))
                .andExpect(jsonPath("$.items[0].explanation").value("Synthetic explanation."))
                .andExpect(jsonPath("$.items[0].source.referenceLabel").value("Synthetic 2000"))
                .andExpect(jsonPath("$.items[0].source.title").value("Synthetic title"))
                .andExpect(jsonPath("$.items[0].source.doi").value("10.9999/synthetic"))
                .andExpect(jsonPath("$.items[0].source.arxivId").value(org.hamcrest.Matchers.nullValue()))
                .andExpect(jsonPath("$.items[0].source.url").value(org.hamcrest.Matchers.nullValue()))
                // minimal contract: nothing else, and no database ids
                .andExpect(jsonPath("$.items[0].id").doesNotExist())
                .andExpect(jsonPath("$.items[0].source.id").doesNotExist())
                .andExpect(jsonPath("$.items[0].category").doesNotExist())
                .andExpect(jsonPath("$.items[0].hook").doesNotExist())
                .andExpect(jsonPath("$.items[0].evidenceLabel").doesNotExist())
                .andExpect(jsonPath("$.items[0].direction").doesNotExist())
                .andExpect(jsonPath("$.page").doesNotExist());
    }

    @ParameterizedTest
    @ValueSource(strings = {"1", "10", "25"})
    void acceptsLimitsInsideTheBounds(String limit) throws Exception {
        when(service.findRelated("synthetic-a", Integer.parseInt(limit))).thenReturn(new RelatedTopicsDto(List.of()));

        mockMvc.perform(get("/api/v1/topics/synthetic-a/related").param("limit", limit))
                .andExpect(status().isOk());

        verify(service).findRelated("synthetic-a", Integer.parseInt(limit));
    }

    @Test
    void emptyResultsReturnHttp200WithAnEmptyItemsArray() throws Exception {
        when(service.findRelated("synthetic-a", 10)).thenReturn(new RelatedTopicsDto(List.of()));

        mockMvc.perform(get("/api/v1/topics/synthetic-a/related"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(0)));
    }

    @Test
    void anEmptyLimitFallsBackToTheDefault() throws Exception {
        when(service.findRelated("synthetic-a", 10)).thenReturn(new RelatedTopicsDto(List.of()));

        mockMvc.perform(get("/api/v1/topics/synthetic-a/related").param("limit", ""))
                .andExpect(status().isOk());

        verify(service).findRelated("synthetic-a", 10);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "26", "1000"})
    void outOfBoundsLimitReturns400ValidationProblemDetail(String limit) throws Exception {
        mockMvc.perform(get("/api/v1/topics/synthetic-a/related").param("limit", limit))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:validation-failed"))
                .andExpect(jsonPath("$.errors[0].field").value("limit"));
        verifyNoInteractions(service);
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "1.5", "99999999999"})
    void nonIntegerLimitReturns400(String limit) throws Exception {
        mockMvc.perform(get("/api/v1/topics/synthetic-a/related").param("limit", limit))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Upper-Case", "has_underscore", "has.dot"})
    void invalidSlugReturns400(String slug) throws Exception {
        mockMvc.perform(get("/api/v1/topics/" + slug + "/related"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors[0].field").value("slug"));
        verify(service, org.mockito.Mockito.never()).findRelated(anyString(), anyInt());
    }

    @Test
    void aMissingOrUnpublishedSourceTopicReturns404() throws Exception {
        when(service.findRelated("no-such-topic", 10)).thenThrow(new TopicNotFoundException("no-such-topic"));

        mockMvc.perform(get("/api/v1/topics/no-such-topic/related"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }
}
