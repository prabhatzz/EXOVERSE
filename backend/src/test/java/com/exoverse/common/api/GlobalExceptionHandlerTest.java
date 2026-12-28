package com.exoverse.common.api;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.exoverse.common.config.CorsProperties;
import com.exoverse.common.config.WebConfig;
import com.exoverse.common.exception.ResourceNotFoundException;
import com.exoverse.experiences.service.ExperienceNotFoundException;
import com.exoverse.topics.service.TopicNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@WebMvcTest(controllers = GlobalExceptionHandlerTest.TestController.class)
@Import({GlobalExceptionHandler.class, WebConfig.class, GlobalExceptionHandlerTest.TestController.class})
@EnableConfigurationProperties(CorsProperties.class)
@TestPropertySource(properties = {
        "spring.mvc.problemdetails.enabled=true",
        "exoverse.cors.allowed-origins=http://localhost:5173"
})
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsProblemDetailOnValidationFailure() throws Exception {
        mockMvc.perform(post("/api/v1/test/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": ""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:validation-failed"))
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("One or more request fields failed validation."))
                .andExpect(jsonPath("$.errors[0].field").value("name"))
                .andExpect(jsonPath("$.errors[0].message").value("must not be blank"));
    }

    @Test
    void treatsIllegalArgumentExceptionAsUnexpectedServerError() throws Exception {
        mockMvc.perform(get("/api/v1/test/illegal-argument"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:internal-error"))
                .andExpect(jsonPath("$.detail").value("An unexpected error occurred."))
                .andExpect(content().string(not(containsString("internal-argument-detail"))));
    }

    @Test
    void returnsSafeProblemDetailOnUnexpectedExceptionWithoutLeakingInternals() throws Exception {
        mockMvc.perform(get("/api/v1/test/unexpected"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:internal-error"))
                .andExpect(jsonPath("$.title").value("Internal Server Error"))
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.detail").value("An unexpected error occurred."))
                .andExpect(content().string(not(containsString("secret-internal-failure"))));
    }

    @Test
    void mapsTopicNotFoundToA404ProblemDetailWithItsCode() throws Exception {
        mockMvc.perform(get("/api/v1/test/topic-not-found"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:topic-not-found"))
                .andExpect(jsonPath("$.title").value("Topic Not Found"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("No published topic with slug 'missing'."))
                .andExpect(jsonPath("$.code").value("TOPIC_NOT_FOUND"));
    }

    /** Proves the handler works from the common abstraction alone, with no feature exception involved. */
    @Test
    void mapsAnyResourceNotFoundSubclassFromItsOwnProblemFields() throws Exception {
        mockMvc.perform(get("/api/v1/test/synthetic-not-found"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:synthetic-not-found"))
                .andExpect(jsonPath("$.title").value("Synthetic Not Found"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("No synthetic thing 'x'."))
                .andExpect(jsonPath("$.code").value("SYNTHETIC_NOT_FOUND"));
    }

    @Test
    void featureNotFoundExceptionsAreResourceNotFoundExceptions() {
        org.assertj.core.api.Assertions.assertThat(new TopicNotFoundException("x"))
                .isInstanceOf(ResourceNotFoundException.class);
        org.assertj.core.api.Assertions.assertThat(new ExperienceNotFoundException("x"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void theGlobalHandlerSourceReferencesNoFeatureModule() throws java.io.IOException {
        String source = java.nio.file.Files.readString(java.nio.file.Path.of(
                "src/main/java/com/exoverse/common/api/GlobalExceptionHandler.java"));
        org.assertj.core.api.Assertions.assertThat(source)
                .doesNotContain("com.exoverse.topics")
                .doesNotContain("com.exoverse.experiences")
                .doesNotContain("TopicNotFoundException")
                .doesNotContain("ExperienceNotFoundException");
    }

    @Test
    void mapsExperienceNotFoundToA404ProblemDetailWithItsCode() throws Exception {
        mockMvc.perform(get("/api/v1/test/experience-not-found"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:experience-not-found"))
                .andExpect(jsonPath("$.title").value("Experience Not Found"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("No published experience with slug 'missing'."))
                .andExpect(jsonPath("$.code").value("EXPERIENCE_NOT_FOUND"));
    }

    @Test
    void mapsPathVariableValidationFailureToTheValidationProblemDetail() throws Exception {
        mockMvc.perform(get("/api/v1/test/validated/NOT_ALLOWED"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:validation-failed"))
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.errors[0].field").value("code"))
                .andExpect(jsonPath("$.errors[0].message").value("must be lowercase letters"));
    }

    @Test
    void allowsConfiguredCorsOriginForApiRoutes() throws Exception {
        mockMvc.perform(options("/api/v1/test/unexpected")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
    }

    @Test
    void mapsAnInvalidRequestParameterToTheValidationProblemDetail() throws Exception {
        mockMvc.perform(get("/api/v1/test/unknown-parameter"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:validation-failed"))
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("One or more request parameters failed validation."))
                .andExpect(jsonPath("$.errors.length()").value(1))
                .andExpect(jsonPath("$.errors[0].field").value("thing"))
                .andExpect(jsonPath("$.errors[0].message").value("must name an existing thing"));
    }

    @Test
    void mapsAParameterOfTheWrongTypeToTheValidationProblemDetailWithoutEchoingIt() throws Exception {
        mockMvc.perform(get("/api/v1/test/typed").param("page", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:validation-failed"))
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.detail").value("One or more request parameters failed validation."))
                .andExpect(jsonPath("$.errors.length()").value(1))
                .andExpect(jsonPath("$.errors[0].field").value("page"))
                .andExpect(jsonPath("$.errors[0].message").value("must be a whole number"))
                .andExpect(content().string(not(containsString("abc"))));
    }

    @Test
    void mapsAMissingRequiredParameterToTheValidationProblemDetail() throws Exception {
        mockMvc.perform(get("/api/v1/test/typed"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("urn:exoverse:error:validation-failed"))
                .andExpect(jsonPath("$.errors.length()").value(1))
                .andExpect(jsonPath("$.errors[0].field").value("page"))
                .andExpect(jsonPath("$.errors[0].message").value("is required"));
    }

    /** The public API is read-only, so a browser on another origin may only read it. */
    @Test
    void refusesACrossOriginWriteEvenFromAConfiguredOrigin() throws Exception {
        for (String method : new String[] {"POST", "PUT", "PATCH", "DELETE"}) {
            mockMvc.perform(options("/api/v1/test/unexpected")
                            .header("Origin", "http://localhost:5173")
                            .header("Access-Control-Request-Method", method))
                    .andExpect(status().isForbidden());
        }
    }

    @RestController
    @RequestMapping("/api/v1/test")
    static class TestController {

        @GetMapping("/unknown-parameter")
        void unknownParameter() {
            throw new com.exoverse.common.exception.InvalidRequestParameterException("thing", "must name an existing thing");
        }

        @GetMapping("/typed")
        void typed(@RequestParam int page) {
            // Bound by Spring MVC before reaching method body
        }

        @PostMapping("/validate")
        void validate(@Valid @RequestBody SamplePayload payload) {
            // Validated by Spring MVC before reaching method body
        }

        @GetMapping("/illegal-argument")
        void illegalArgument() {
            throw new IllegalArgumentException("internal-argument-detail");
        }

        @GetMapping("/unexpected")
        void unexpected() {
            throw new RuntimeException("secret-internal-failure");
        }

        @GetMapping("/topic-not-found")
        void topicNotFound() {
            throw new TopicNotFoundException("missing");
        }

        @GetMapping("/synthetic-not-found")
        void syntheticNotFound() {
            throw new SyntheticNotFoundException();
        }

        @GetMapping("/experience-not-found")
        void experienceNotFound() {
            throw new ExperienceNotFoundException("missing");
        }

        @GetMapping("/validated/{code}")
        void validated(@PathVariable @Pattern(regexp = "[a-z]+", message = "must be lowercase letters") String code) {
            // Validated by Spring MVC before reaching method body
        }
    }

    record SamplePayload(@NotBlank String name) {
    }

    static class SyntheticNotFoundException extends ResourceNotFoundException {
        SyntheticNotFoundException() {
            super("No synthetic thing 'x'.", java.net.URI.create("urn:exoverse:error:synthetic-not-found"),
                    "Synthetic Not Found", "SYNTHETIC_NOT_FOUND");
        }
    }
}
