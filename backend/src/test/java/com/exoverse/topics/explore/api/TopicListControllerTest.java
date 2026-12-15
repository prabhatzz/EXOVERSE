package com.exoverse.topics.explore.api;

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
import com.exoverse.common.domain.EvidenceLabel;
import com.exoverse.topics.api.dto.CategoryDto;
import com.exoverse.topics.domain.ResearchStatus;
import com.exoverse.topics.explore.service.CategoryNotFoundException;
import com.exoverse.topics.explore.service.TopicListService;
import com.exoverse.topics.search.api.dto.TopicSearchItemDto;
import com.exoverse.topics.search.api.dto.TopicSearchPageDto;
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
        when(service.list(null, 0, 20)).thenReturn(new TopicSearchPageDto(List.of(ITEM), 0, 20, 1, 1));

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
        when(service.list("syn-cat", 2, 5)).thenReturn(new TopicSearchPageDto(List.of(), 2, 5, 7, 2));

        mockMvc.perform(get("/api/v1/topics").param("category", "syn-cat").param("page", "2").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(0)))
                .andExpect(jsonPath("$.totalItems").value(7));
        verify(service).list("syn-cat", 2, 5);
    }

    @Test
    void anUnknownCategoryIsANotFoundProblem() throws Exception {
        when(service.list("syn-unknown", 0, 20)).thenThrow(new CategoryNotFoundException("syn-unknown"));

        mockMvc.perform(get("/api/v1/topics").param("category", "syn-unknown"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:category-not-found"))
                .andExpect(jsonPath("$.title").value("Category Not Found"))
                .andExpect(jsonPath("$.code").value("CATEGORY_NOT_FOUND"));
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
        when(service.list(any(), anyInt(), anyInt())).thenThrow(new IllegalStateException("synthetic secret detail"));

        mockMvc.perform(get("/api/v1/topics"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:internal-error"))
                .andExpect(jsonPath("$.detail").value("An unexpected error occurred."));
    }

    @Test
    void onlyGetIsSupported() throws Exception {
        mockMvc.perform(post("/api/v1/topics")).andExpect(status().isMethodNotAllowed());
    }
}
