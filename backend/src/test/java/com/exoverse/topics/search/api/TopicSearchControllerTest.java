package com.exoverse.topics.search.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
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
import com.exoverse.topics.api.TopicController;
import com.exoverse.topics.api.dto.CategoryDto;
import com.exoverse.topics.api.dto.TopicDetailDto;
import com.exoverse.common.domain.EvidenceLabel;
import com.exoverse.topics.domain.ResearchStatus;
import com.exoverse.topics.search.api.dto.TopicSearchItemDto;
import com.exoverse.topics.search.api.dto.TopicSearchPageDto;
import com.exoverse.topics.search.service.TopicSearchService;
import com.exoverse.topics.service.TopicService;
import jakarta.persistence.Entity;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.stream.Stream;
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
 * HTTP contract of {@code GET /api/v1/topics/search} alongside {@link TopicController} to verify
 * path routing specificity ({@code /search} vs {@code /{slug}}). Sample values are synthetic test
 * fixtures, not approved scientific data.
 */
@WebMvcTest(controllers = {TopicSearchController.class, TopicController.class})
@Import({GlobalExceptionHandler.class, WebConfig.class})
@EnableConfigurationProperties(CorsProperties.class)
@TestPropertySource(properties = {
        "spring.mvc.problemdetails.enabled=true",
        "exoverse.cors.allowed-origins=http://localhost:5173"
})
class TopicSearchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TopicSearchService topicSearchService;

    @MockitoBean
    private TopicService topicService;

    private static TopicSearchItemDto sampleItem() {
        return new TopicSearchItemDto(
                "synthetic-world",
                "Synthetic World",
                new CategoryDto("exoplanets", "Exoplanets"),
                "A synthetic one-line hook.",
                EvidenceLabel.ESTABLISHED,
                ResearchStatus.UNDER_INVESTIGATION);
    }

    @Test
    void returnsPagedSummaryDtoWithDefaultPageAndSizeAndOmitsHeroImage() throws Exception {
        TopicSearchPageDto page = new TopicSearchPageDto(List.of(sampleItem()), 0, 20, 1L, 1);
        when(topicSearchService.search("synthetic", 0, 20)).thenReturn(page);

        mockMvc.perform(get("/api/v1/topics/search").param("q", "synthetic"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalItems").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].slug").value("synthetic-world"))
                .andExpect(jsonPath("$.items[0].name").value("Synthetic World"))
                .andExpect(jsonPath("$.items[0].category.slug").value("exoplanets"))
                .andExpect(jsonPath("$.items[0].category.name").value("Exoplanets"))
                .andExpect(jsonPath("$.items[0].hook").value("A synthetic one-line hook."))
                .andExpect(jsonPath("$.items[0].evidenceLabel").value("ESTABLISHED"))
                .andExpect(jsonPath("$.items[0].researchStatus").value("UNDER_INVESTIGATION"))
                .andExpect(jsonPath("$.items[0].heroImage").doesNotExist());

        verifyNoInteractions(topicService);
    }

    @Test
    void validQueryWithNoMatchesReturnsHttp200AndEmptyItemsArray() throws Exception {
        when(topicSearchService.search("nonexistent", 0, 20))
                .thenReturn(new TopicSearchPageDto(List.of(), 0, 20, 0L, 0));

        mockMvc.perform(get("/api/v1/topics/search").param("q", "nonexistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(0)))
                .andExpect(jsonPath("$.totalItems").value(0))
                .andExpect(jsonPath("$.totalPages").value(0));
    }

    @Test
    void trimsLeadingAndTrailingWhitespaceBeforeValidatingBoundsAndCallingService() throws Exception {
        String eighty = "a".repeat(80);
        when(topicSearchService.search("io", 1, 50))
                .thenReturn(new TopicSearchPageDto(List.of(), 1, 50, 0L, 0));
        when(topicSearchService.search(eighty, 0, 1))
                .thenReturn(new TopicSearchPageDto(List.of(), 0, 1, 0L, 0));

        mockMvc.perform(get("/api/v1/topics/search")
                        .param("q", "   io   ")
                        .param("page", "1")
                        .param("size", "50"))
                .andExpect(status().isOk());
        verify(topicSearchService).search("io", 1, 50);

        mockMvc.perform(get("/api/v1/topics/search")
                        .param("q", "  " + eighty + "  ")
                        .param("page", "0")
                        .param("size", "1"))
                .andExpect(status().isOk());
        verify(topicSearchService).search(eighty, 0, 1);
    }

    @Test
    void nonBreakingSpaceWrappedQueryIsNormalizedBeforeCallingService() throws Exception {
        when(topicSearchService.search("ab", 0, 20))
                .thenReturn(new TopicSearchPageDto(List.of(), 0, 20, 0L, 0));

        mockMvc.perform(get("/api/v1/topics/search").param("q", "\u00A0ab\u00A0"))
                .andExpect(status().isOk());

        verify(topicSearchService).search("ab", 0, 20);
    }

    @Test
    void missingQueryParameterReturns400ValidationProblemDetail() throws Exception {
        mockMvc.perform(get("/api/v1/topics/search"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:validation-failed"))
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors[0].field").value("q"));
        verifyNoInteractions(topicSearchService);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "\t\n", "\u00A0\u00A0", "\u2007\u202F", "\u00A0a\u00A0", "a", "   a   "})
    void blankOrTooShortQueryReturns400ValidationProblemDetail(String badQuery) throws Exception {
        mockMvc.perform(get("/api/v1/topics/search").param("q", badQuery))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:validation-failed"))
                .andExpect(jsonPath("$.errors[0].field").value("q"));
        verifyNoInteractions(topicSearchService);
    }

    @Test
    void queryLongerThan80CharactersAfterTrimmingReturns400() throws Exception {
        mockMvc.perform(get("/api/v1/topics/search").param("q", "a".repeat(81)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:validation-failed"))
                .andExpect(jsonPath("$.errors[0].field").value("q"));
        verifyNoInteractions(topicSearchService);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-5", "51"})
    void outOfBoundsSizeReturns400ValidationProblemDetail(String badSize) throws Exception {
        mockMvc.perform(get("/api/v1/topics/search").param("q", "mars").param("size", badSize))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:validation-failed"))
                .andExpect(jsonPath("$.errors[0].field").value("size"));
        verifyNoInteractions(topicSearchService);
    }

    @Test
    void negativePageReturns400ValidationProblemDetail() throws Exception {
        mockMvc.perform(get("/api/v1/topics/search").param("q", "mars").param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:validation-failed"))
                .andExpect(jsonPath("$.errors[0].field").value("page"));
        verifyNoInteractions(topicSearchService);
    }

    @Test
    void nonNumericPageOrSizeReturns400ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/v1/topics/search").param("q", "mars").param("page", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

        mockMvc.perform(get("/api/v1/topics/search").param("q", "mars").param("size", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        verifyNoInteractions(topicSearchService);
    }

    @Test
    void topicSlugEndpointContinuesToRouteAlongsideSearchEndpoint() throws Exception {
        TopicDetailDto detail = new TopicDetailDto(
                "synthetic-world", "Synthetic World",
                new CategoryDto("exoplanets", "Exoplanets"),
                EvidenceLabel.OBSERVED, ResearchStatus.NONE, null,
                "Hook", null, List.of(), List.of(), List.of(), List.of(), null);
        when(topicService.getBySlug("synthetic-world")).thenReturn(detail);

        mockMvc.perform(get("/api/v1/topics/synthetic-world"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug").value("synthetic-world"));
        verifyNoInteractions(topicSearchService);
    }

    @Test
    void unexpectedServiceFailureReturnsSafe500WithoutLeakingDetails() throws Exception {
        when(topicSearchService.search("mars", 0, 20))
                .thenThrow(new IllegalStateException("jdbc:mysql://internal-secret-db"));

        mockMvc.perform(get("/api/v1/topics/search").param("q", "mars"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:internal-error"))
                .andExpect(jsonPath("$.detail").value("An unexpected error occurred."))
                .andExpect(content().string(not(containsString("internal-secret-db"))));
    }

    @Test
    void onlyGetIsSupportedOnSearchPath() throws Exception {
        mockMvc.perform(post("/api/v1/topics/search").param("q", "mars"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        verifyNoInteractions(topicSearchService);
    }

    @Test
    void noControllerMethodAcceptsOrReturnsAnEntityOrDomainType() {
        List<Method> endpoints = Stream.of(TopicSearchController.class.getDeclaredMethods())
                .filter(method -> Modifier.isPublic(method.getModifiers()))
                .toList();

        assertThat(endpoints).isNotEmpty();
        endpoints.forEach(method -> Stream.concat(
                Stream.of(method.getReturnType()),
                Stream.of(method.getParameterTypes())).forEach(type -> {
                    assertThat(type.isAnnotationPresent(Entity.class))
                            .as("%s uses entity %s", method, type).isFalse();
                    assertThat(type.getPackageName())
                            .as("%s uses domain type %s", method, type)
                            .isNotEqualTo("com.exoverse.topics.domain");
                }));
    }
}
