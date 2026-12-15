package com.exoverse.topics.category.api;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.exoverse.common.api.GlobalExceptionHandler;
import com.exoverse.common.config.CorsProperties;
import com.exoverse.common.config.WebConfig;
import com.exoverse.topics.category.api.dto.CategoriesDto;
import com.exoverse.topics.category.api.dto.CategorySummaryDto;
import com.exoverse.topics.category.service.CategoryService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** HTTP contract of {@code GET /api/v1/categories}. Sample values are synthetic test fixtures. */
@WebMvcTest(controllers = CategoryController.class)
@Import({GlobalExceptionHandler.class, WebConfig.class})
@EnableConfigurationProperties(CorsProperties.class)
@TestPropertySource(properties = {
        "spring.mvc.problemdetails.enabled=true",
        "exoverse.cors.allowed-origins=http://localhost:5173"
})
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoryService service;

    @Test
    void returnsTheEnvelopeInServiceOrderWithoutDatabaseIds() throws Exception {
        when(service.listCategories()).thenReturn(new CategoriesDto(List.of(
                new CategorySummaryDto("syn-first", "Synthetic first", 3),
                new CategorySummaryDto("syn-empty", "Synthetic empty", 0))));

        mockMvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.items", hasSize(2)))
                .andExpect(jsonPath("$.items[0].slug").value("syn-first"))
                .andExpect(jsonPath("$.items[0].name").value("Synthetic first"))
                .andExpect(jsonPath("$.items[0].publishedTopicCount").value(3))
                .andExpect(jsonPath("$.items[1].slug").value("syn-empty"))
                .andExpect(jsonPath("$.items[1].publishedTopicCount").value(0))
                .andExpect(jsonPath("$.items[0].id").doesNotExist())
                .andExpect(jsonPath("$.items[0].displayOrder").doesNotExist());
    }

    @Test
    void anEmptyCatalogueIsAnEmptyList() throws Exception {
        when(service.listCategories()).thenReturn(new CategoriesDto(List.of()));

        mockMvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(0)));
    }

    @Test
    void onlyGetIsAllowed() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/v1/categories"))
                .andExpect(status().isMethodNotAllowed());
    }
}
