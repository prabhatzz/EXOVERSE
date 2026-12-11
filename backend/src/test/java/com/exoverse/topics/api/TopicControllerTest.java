package com.exoverse.topics.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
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
import com.exoverse.experiences.api.dto.ExperienceSummaryDto;
import com.exoverse.topics.api.dto.Agreement;
import com.exoverse.topics.api.dto.CategoryDto;
import com.exoverse.topics.api.dto.KeyPropertyDto;
import com.exoverse.topics.api.dto.ReferenceDto;
import com.exoverse.topics.api.dto.TopicDetailDto;
import com.exoverse.topics.api.dto.UncertaintyDto;
import com.exoverse.topics.domain.DatePrecision;
import com.exoverse.common.domain.EvidenceLabel;
import com.exoverse.topics.domain.LimitFlag;
import com.exoverse.topics.domain.ResearchStatus;
import com.exoverse.topics.domain.ValueKind;
import com.exoverse.topics.service.TopicNotFoundException;
import com.exoverse.topics.service.TopicService;
import jakarta.persistence.Entity;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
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
 * HTTP contract of GET /api/v1/topics/{slug}. The sample values here are illustrative test
 * inputs; they are not approved seed data.
 */
@WebMvcTest(controllers = TopicController.class)
@Import({GlobalExceptionHandler.class, WebConfig.class})
@EnableConfigurationProperties(CorsProperties.class)
@TestPropertySource(properties = {
        "spring.mvc.problemdetails.enabled=true",
        "exoverse.cors.allowed-origins=http://localhost:5173"
})
class TopicControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TopicService topicService;

    private static TopicDetailDto sample() {
        return sample(null);
    }

    private static TopicDetailDto sample(ExperienceSummaryDto experience) {
        ReferenceDto reference = new ReferenceDto("Agol et al. 2021", "10.3847/psj/abd022", null,
                "https://doi.org/10.3847/psj/abd022", "2021-01-22", DatePrecision.DAY);
        KeyPropertyDto radius = new KeyPropertyDto("planet_radius", "Planet radius", new BigDecimal("0.92"), null,
                "Earth radii", new UncertaintyDto(new BigDecimal("0.013"), new BigDecimal("0.012")), LimitFlag.NONE,
                ValueKind.MEASURED, EvidenceLabel.OBSERVED, reference, 1, Agreement.SINGLE);
        KeyPropertyDto eccentricity = new KeyPropertyDto("planet_eccentricity", "Eccentricity", new BigDecimal("0.085"),
                null, "dimensionless", null, LimitFlag.UPPER, ValueKind.MEASURED, EvidenceLabel.OBSERVED, reference, 1,
                Agreement.SINGLE);
        return new TopicDetailDto("trappist-1e", "TRAPPIST-1e",
                new CategoryDto("exoplanets-life", "Exoplanets & Search for Life"), EvidenceLabel.OBSERVED,
                ResearchStatus.NONE, null, "A short hook.", null, List.of(radius, eccentricity), List.of(), List.of(),
                List.of(), experience);
    }

    // ---- success -----------------------------------------------------------------------------

    @Test
    void returnsTheTopicWithEvidenceLabelAndResearchStatusAsSeparateFields() throws Exception {
        when(topicService.getBySlug("trappist-1e")).thenReturn(sample());

        mockMvc.perform(get("/api/v1/topics/trappist-1e"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.slug").value("trappist-1e"))
                .andExpect(jsonPath("$.name").value("TRAPPIST-1e"))
                .andExpect(jsonPath("$.category.slug").value("exoplanets-life"))
                .andExpect(jsonPath("$.evidenceLabel").value("OBSERVED"))
                .andExpect(jsonPath("$.researchStatus").value("NONE"))
                .andExpect(jsonPath("$.hook").value("A short hook."));
    }

    @Test
    void eachKeyPropertyCarriesUnitUncertaintyKindLabelAndReference() throws Exception {
        when(topicService.getBySlug("trappist-1e")).thenReturn(sample());

        mockMvc.perform(get("/api/v1/topics/trappist-1e"))
                .andExpect(jsonPath("$.keyProperties[0].key").value("planet_radius"))
                .andExpect(jsonPath("$.keyProperties[0].value").value(0.92))
                .andExpect(jsonPath("$.keyProperties[0].unit").value("Earth radii"))
                .andExpect(jsonPath("$.keyProperties[0].uncertainty.plus").value(0.013))
                .andExpect(jsonPath("$.keyProperties[0].uncertainty.minus").value(0.012))
                .andExpect(jsonPath("$.keyProperties[0].limit").value("NONE"))
                .andExpect(jsonPath("$.keyProperties[0].valueKind").value("MEASURED"))
                .andExpect(jsonPath("$.keyProperties[0].evidenceLabel").value("OBSERVED"))
                .andExpect(jsonPath("$.keyProperties[0].reference.referenceLabel").value("Agol et al. 2021"))
                .andExpect(jsonPath("$.keyProperties[0].reference.doi").value("10.3847/psj/abd022"))
                .andExpect(jsonPath("$.keyProperties[0].reference.publishedOn").value("2021-01-22"))
                .andExpect(jsonPath("$.keyProperties[0].reference.publishedOnPrecision").value("DAY"))
                .andExpect(jsonPath("$.keyProperties[0].measurementCount").value(1))
                .andExpect(jsonPath("$.keyProperties[0].agreement").value("SINGLE"));
    }

    @Test
    void aTopicWithoutAPublishedExperienceSerialisesAnExplicitNullExperience() throws Exception {
        when(topicService.getBySlug("trappist-1e")).thenReturn(sample());

        mockMvc.perform(get("/api/v1/topics/trappist-1e"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.experience").hasJsonPath())
                .andExpect(jsonPath("$.experience").value(nullValue()))
                .andExpect(content().string(containsString("\"experience\":null")));
    }

    @Test
    void aPublishedExperienceIsSerialisedAsExactlySlugTitleAndType() throws Exception {
        when(topicService.getBySlug("trappist-1e")).thenReturn(
                sample(new ExperienceSummaryDto("syn-viewer", "Synthetic viewer", "SYNTHETIC_TYPE")));

        mockMvc.perform(get("/api/v1/topics/trappist-1e"))
                .andExpect(jsonPath("$.experience.slug").value("syn-viewer"))
                .andExpect(jsonPath("$.experience.title").value("Synthetic viewer"))
                .andExpect(jsonPath("$.experience.experienceType").value("SYNTHETIC_TYPE"))
                .andExpect(jsonPath("$.experience.length()").value(3));
    }

    @Test
    void absentValuesAreSerialisedAsNullAndNeverAsZero() throws Exception {
        when(topicService.getBySlug("trappist-1e")).thenReturn(sample());

        mockMvc.perform(get("/api/v1/topics/trappist-1e"))
                .andExpect(jsonPath("$.overview").hasJsonPath())
                .andExpect(jsonPath("$.overview").value(nullValue()))
                .andExpect(jsonPath("$.researchStatusNote").value(nullValue()))
                .andExpect(jsonPath("$.keyProperties[0].valueText").hasJsonPath())
                .andExpect(jsonPath("$.keyProperties[0].valueText").value(nullValue()))
                .andExpect(jsonPath("$.keyProperties[1].limit").value("UPPER"))
                .andExpect(jsonPath("$.keyProperties[1].uncertainty").hasJsonPath())
                .andExpect(jsonPath("$.keyProperties[1].uncertainty").value(nullValue()));
    }

    @Test
    void mediaIsAnEmptyArrayAndNoObsoleteOrInternalFieldsAppear() throws Exception {
        when(topicService.getBySlug("trappist-1e")).thenReturn(sample());

        mockMvc.perform(get("/api/v1/topics/trappist-1e"))
                .andExpect(jsonPath("$.media").isArray())
                .andExpect(jsonPath("$.media").isEmpty())
                .andExpect(jsonPath("$.evidenceStatus").doesNotExist())
                .andExpect(jsonPath("$..provider").doesNotExist())
                .andExpect(jsonPath("$..id").doesNotExist())
                .andExpect(jsonPath("$..sourceId").doesNotExist());
    }

    @Test
    void noFieldForFutureMilestonesIsInvented() throws Exception {
        when(topicService.getBySlug("trappist-1e")).thenReturn(sample());

        mockMvc.perform(get("/api/v1/topics/trappist-1e"))
                .andExpect(jsonPath("$.relatedPreview").doesNotExist())
                .andExpect(jsonPath("$.experience").doesNotExist())
                .andExpect(jsonPath("$.whatWeKnow").doesNotExist())
                .andExpect(jsonPath("$.whatRemainsUnknown").doesNotExist())
                .andExpect(jsonPath("$.keyProperties[0].primaryChangedOn").doesNotExist());
    }

    // ---- invalid slug ------------------------------------------------------------------------

    @ParameterizedTest
    @ValueSource(strings = {"Trappist-1e", "trappist_1e", "trappist%201e", "TRAPPIST"})
    void rejectsASlugThatIsNotLowercaseLettersDigitsAndHyphens(String slug) throws Exception {
        mockMvc.perform(get("/api/v1/topics/" + slug))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:validation-failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors[0].field").value("slug"));
        verifyNoInteractions(topicService);
    }

    @Test
    void rejectsASlugLongerThanOneHundredTwentyCharacters() throws Exception {
        mockMvc.perform(get("/api/v1/topics/" + "a".repeat(121)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("slug"));
        verifyNoInteractions(topicService);
    }

    @Test
    void acceptsASlugOfExactlyOneHundredTwentyCharacters() throws Exception {
        String slug = "a".repeat(120);
        when(topicService.getBySlug(slug)).thenThrow(new TopicNotFoundException(slug));

        mockMvc.perform(get("/api/v1/topics/" + slug)).andExpect(status().isNotFound());
    }

    // ---- not found ---------------------------------------------------------------------------

    @Test
    void anUnknownOrUnpublishedSlugIsNotFoundWithTheStandardProblemBodyAndCode() throws Exception {
        when(topicService.getBySlug("no-such-topic")).thenThrow(new TopicNotFoundException("no-such-topic"));

        mockMvc.perform(get("/api/v1/topics/no-such-topic"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:topic-not-found"))
                .andExpect(jsonPath("$.title").value("Topic Not Found"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("No published topic with slug 'no-such-topic'."))
                .andExpect(jsonPath("$.code").value("TOPIC_NOT_FOUND"));
    }

    // ---- unexpected errors and methods -------------------------------------------------------

    @Test
    void anUnexpectedFailureIsAGenericServerErrorThatLeaksNothing() throws Exception {
        when(topicService.getBySlug("trappist-1e")).thenThrow(new IllegalStateException("jdbc:mysql://secret-host"));

        mockMvc.perform(get("/api/v1/topics/trappist-1e"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:internal-error"))
                .andExpect(jsonPath("$.detail").value("An unexpected error occurred."))
                .andExpect(content().string(not(containsString("secret-host"))));
    }

    @Test
    void onlyGetIsSupported() throws Exception {
        mockMvc.perform(post("/api/v1/topics/trappist-1e"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        verifyNoInteractions(topicService);
    }

    // ---- no entity crosses the HTTP boundary -------------------------------------------------

    @Test
    void noControllerMethodAcceptsOrReturnsAnEntity() {
        List<Method> endpoints = Stream.of(TopicController.class.getDeclaredMethods())
                .filter(method -> Modifier.isPublic(method.getModifiers()))
                .toList();

        assertThat(endpoints).isNotEmpty();
        endpoints.forEach(method -> {
            Stream.concat(Stream.of(method.getReturnType()), Stream.of(method.getParameterTypes())).forEach(type -> {
                assertThat(type.isAnnotationPresent(Entity.class)).as("%s uses entity %s", method, type).isFalse();
                assertThat(type.getPackageName()).as("%s uses domain type %s", method, type)
                        .isNotEqualTo("com.exoverse.topics.domain");
            });
        });
    }
}
