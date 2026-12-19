package com.exoverse.topics.explore.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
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
import com.exoverse.common.exception.InvalidRequestParameterException;
import com.exoverse.common.domain.EvidenceLabel;
import com.exoverse.topics.api.dto.CategoryDto;
import com.exoverse.topics.domain.ResearchStatus;
import com.exoverse.topics.explore.service.TopicListService;
import com.exoverse.topics.explore.service.TopicListServiceImpl;
import com.exoverse.topics.search.api.dto.TopicSearchItemDto;
import com.exoverse.topics.search.api.dto.TopicSearchPageDto;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** HTTP contract of {@code GET /api/v1/topics}. Sample values are synthetic test fixtures. */
@WebMvcTest(controllers = TopicListController.class)
@Import({GlobalExceptionHandler.class, WebConfig.class})
@EnableConfigurationProperties(CorsProperties.class)
@TestPropertySource(properties = {
        "spring.mvc.problemdetails.enabled=true",
        "exoverse.cors.allowed-origins=http://localhost:5173"
})
class TopicListControllerTest {

    private static final TopicSearchItemDto ITEM = new TopicSearchItemDto("syn-world", "Synthetic World",
            new CategoryDto("syn-cat", "Synthetic category"), "A synthetic hook.",
            EvidenceLabel.HYPOTHESIS, ResearchStatus.UNDER_INVESTIGATION);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TopicListService service;

    @Test
    void returnsThePageEnvelopeWithDefaultPageAndSizeAndNoCategory() throws Exception {
        when(service.list(null, null, 0, 20)).thenReturn(new TopicSearchPageDto(List.of(ITEM), 0, 20, 1, 1));

        mockMvc.perform(get("/api/v1/topics"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].slug").value("syn-world"))
                .andExpect(jsonPath("$.items[0].name").value("Synthetic World"))
                .andExpect(jsonPath("$.items[0].category.slug").value("syn-cat"))
                .andExpect(jsonPath("$.items[0].category.name").value("Synthetic category"))
                .andExpect(jsonPath("$.items[0].hook").value("A synthetic hook."))
                .andExpect(jsonPath("$.items[0].evidenceLabel").value("HYPOTHESIS"))
                .andExpect(jsonPath("$.items[0].researchStatus").value("UNDER_INVESTIGATION"))
                .andExpect(jsonPath("$.items[0].id").doesNotExist())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalItems").value(1))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    void passesCategoryPageAndSizeToTheService() throws Exception {
        when(service.list("syn-cat", null, 2, 5)).thenReturn(new TopicSearchPageDto(List.of(), 2, 5, 7, 2));

        mockMvc.perform(get("/api/v1/topics").param("category", "syn-cat").param("page", "2").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(0)))
                .andExpect(jsonPath("$.totalItems").value(7));
        verify(service).list("syn-cat", null, 2, 5);
    }

    /** Blueprint v0.3 section 7: category must be a known code, else 400, in the standard validation format. */
    @Test
    void anUnknownCategoryIsAValidationProblem() throws Exception {
        when(service.list("syn-unknown", null, 0, 20)).thenThrow(unknownCategory());

        mockMvc.perform(get("/api/v1/topics").param("category", "syn-unknown"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:validation-failed"))
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0].field").value("category"))
                .andExpect(jsonPath("$.errors[0].message").value("must be the slug of an existing collection"))
                .andExpect(jsonPath("$.code").doesNotExist());
    }

    @Test
    void anUnknownCategoryIsAValidationProblemWithAnEvidenceLabelOrAPage() throws Exception {
        when(service.list("syn-unknown", EvidenceLabel.OBSERVED, 0, 20)).thenThrow(unknownCategory());
        when(service.list("syn-unknown", null, 3, 20)).thenThrow(unknownCategory());

        mockMvc.perform(get("/api/v1/topics").param("category", "syn-unknown").param("evidence", "OBSERVED"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:validation-failed"))
                .andExpect(jsonPath("$.errors[0].field").value("category"));
        mockMvc.perform(get("/api/v1/topics").param("category", "syn-unknown").param("page", "3"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:validation-failed"))
                .andExpect(jsonPath("$.errors[0].field").value("category"));
    }

    private static InvalidRequestParameterException unknownCategory() {
        return new InvalidRequestParameterException("category", TopicListServiceImpl.UNKNOWN_CATEGORY_MESSAGE);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "Syn-Cat", "syn cat", "syn_cat", "syn/cat"})
    void rejectsAMalformedCategory(String category) throws Exception {
        mockMvc.perform(get("/api/v1/topics").param("category", category))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:validation-failed"))
                .andExpect(jsonPath("$.errors[0].field").value("category"));
        verifyNoInteractions(service);
    }

    @Test
    void rejectsACategoryLongerThan120Characters() throws Exception {
        mockMvc.perform(get("/api/v1/topics").param("category", "a".repeat(121)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("category"));
    }

    @Test
    void rejectsANegativePage() throws Exception {
        mockMvc.perform(get("/api/v1/topics").param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:validation-failed"))
                .andExpect(jsonPath("$.errors[0].field").value("page"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "51"})
    void rejectsAnOutOfRangeSize(String size) throws Exception {
        mockMvc.perform(get("/api/v1/topics").param("size", size))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("size"));
    }

    @Test
    void rejectsANonNumericPageOrSize() throws Exception {
        mockMvc.perform(get("/api/v1/topics").param("page", "abc")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/topics").param("size", "abc")).andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void anUnexpectedFailureIsAGenericServerErrorThatLeaksNothing() throws Exception {
        when(service.list(any(), any(), anyInt(), anyInt())).thenThrow(new IllegalStateException("synthetic secret detail"));

        mockMvc.perform(get("/api/v1/topics"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:internal-error"))
                .andExpect(jsonPath("$.detail").value("An unexpected error occurred."));
    }

    @Test
    void onlyGetIsSupported() throws Exception {
        mockMvc.perform(post("/api/v1/topics")).andExpect(status().isMethodNotAllowed());
    }

    // ---- the evidence filter ----------------------------------------------------------------

    @ParameterizedTest
    @EnumSource(EvidenceLabel.class)
    void passesEachEvidenceLabelToTheService(EvidenceLabel evidence) throws Exception {
        when(service.list(null, evidence, 0, 20)).thenReturn(new TopicSearchPageDto(List.of(ITEM), 0, 20, 1, 1));

        mockMvc.perform(get("/api/v1/topics").param("evidence", evidence.name()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(1)));
        verify(service).list(null, evidence, 0, 20);
    }

    @Test
    void passesCategoryEvidencePageAndSizeTogether() throws Exception {
        when(service.list("syn-cat", EvidenceLabel.SPECULATIVE, 1, 5))
                .thenReturn(new TopicSearchPageDto(List.of(), 1, 5, 6, 2));

        mockMvc.perform(get("/api/v1/topics").param("category", "syn-cat").param("evidence", "SPECULATIVE")
                        .param("page", "1").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(6))
                .andExpect(jsonPath("$.totalPages").value(2));
        verify(service).list("syn-cat", EvidenceLabel.SPECULATIVE, 1, 5);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "observed", "Observed", "UNKNOWN", "OBSERVED,HYPOTHESIS", " OBSERVED", "OBSERVED ",
            "UNDER_INVESTIGATION", "MEASURED"})
    void rejectsAnUnknownEvidenceLabelWithoutCallingTheService(String evidence) throws Exception {
        mockMvc.perform(get("/api/v1/topics").param("evidence", evidence))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:validation-failed"))
                .andExpect(jsonPath("$.errors[0].field").value("evidence"))
                .andExpect(jsonPath("$.errors[0].message")
                        .value("must be one of OBSERVED, ESTABLISHED, THEORETICAL, HYPOTHESIS, SPECULATIVE"));
        verifyNoInteractions(service);
    }

    @Test
    void theEvidencePatternListsExactlyTheEvidenceLabels() {
        String pattern = TopicListController.EVIDENCE_PATTERN;
        Set<String> listed = Set.of(pattern.substring(pattern.indexOf('(') + 1, pattern.lastIndexOf(')')).split("\\|"));
        Set<String> labels = Arrays.stream(EvidenceLabel.values()).map(Enum::name).collect(Collectors.toSet());

        assertThat(listed).isEqualTo(labels);
    }
}
