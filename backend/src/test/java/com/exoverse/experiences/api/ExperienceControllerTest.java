package com.exoverse.experiences.api;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.exoverse.common.api.GlobalExceptionHandler;
import com.exoverse.common.config.CorsProperties;
import com.exoverse.common.config.WebConfig;
import com.exoverse.experiences.api.dto.ExperienceDetailDto;
import com.exoverse.experiences.service.ExperienceNotFoundException;
import com.exoverse.experiences.service.ExperienceService;
import com.exoverse.common.domain.EvidenceLabel;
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
 * HTTP contract of {@code GET /api/v1/experiences/{slug}}. Sample values are synthetic test
 * fixtures, not approved content.
 */
@WebMvcTest(controllers = ExperienceController.class)
@Import({GlobalExceptionHandler.class, WebConfig.class})
@EnableConfigurationProperties(CorsProperties.class)
@TestPropertySource(properties = {
        "spring.mvc.problemdetails.enabled=true",
        "exoverse.cors.allowed-origins=http://localhost:5173"
})
class ExperienceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ExperienceService service;

    @Test
    void aPublishedExperienceReturnsExactlyTheContractFields() throws Exception {
        when(service.getBySlug("synthetic-viewer")).thenReturn(new ExperienceDetailDto(
                "synthetic-viewer", "Synthetic viewer", "SYNTHETIC_TYPE", EvidenceLabel.THEORETICAL,
                "Synthetic description."));

        mockMvc.perform(get("/api/v1/experiences/synthetic-viewer"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.slug").value("synthetic-viewer"))
                .andExpect(jsonPath("$.title").value("Synthetic viewer"))
                .andExpect(jsonPath("$.experienceType").value("SYNTHETIC_TYPE"))
                .andExpect(jsonPath("$.evidenceLabel").value("THEORETICAL"))
                .andExpect(jsonPath("$.description").value("Synthetic description."))
                // minimal contract: no ids, config, status, topics or media
                .andExpect(jsonPath("$.id").doesNotExist())
                .andExpect(jsonPath("$.config").doesNotExist())
                .andExpect(jsonPath("$.publicationStatus").doesNotExist())
                .andExpect(jsonPath("$.topics").doesNotExist())
                .andExpect(jsonPath("$.media").doesNotExist());
    }

    @Test
    void aMissingDescriptionIsSerializedAsNull() throws Exception {
        when(service.getBySlug("synthetic-viewer")).thenReturn(new ExperienceDetailDto(
                "synthetic-viewer", "Synthetic viewer", "SYNTHETIC_TYPE", EvidenceLabel.OBSERVED, null));

        mockMvc.perform(get("/api/v1/experiences/synthetic-viewer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value(nullValue()));
    }

    /** The service reports unknown, DRAFT and RETIRED experiences the same way. */
    @Test
    void aMissingOrUnpublishedExperienceReturns404WithTheExperienceProblemType() throws Exception {
        when(service.getBySlug("synthetic-missing")).thenThrow(new ExperienceNotFoundException("synthetic-missing"));

        mockMvc.perform(get("/api/v1/experiences/synthetic-missing"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:experience-not-found"))
                .andExpect(jsonPath("$.title").value("Experience Not Found"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.code").value("EXPERIENCE_NOT_FOUND"))
                .andExpect(jsonPath("$.detail").value("No published experience with slug 'synthetic-missing'."));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Upper-Case", "has_underscore", "has.dot", "has%20space"})
    void anInvalidSlugReturns400WithoutCallingTheService(String slug) throws Exception {
        mockMvc.perform(get("/api/v1/experiences/" + slug))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:validation-failed"))
                .andExpect(jsonPath("$.errors[0].field").value("slug"));
        verify(service, never()).getBySlug(anyString());
    }

    @Test
    void aSlugLongerThan120CharactersReturns400() throws Exception {
        mockMvc.perform(get("/api/v1/experiences/" + "a".repeat(121)))
                .andExpect(status().isBadRequest());
        verify(service, never()).getBySlug(anyString());
    }
}
