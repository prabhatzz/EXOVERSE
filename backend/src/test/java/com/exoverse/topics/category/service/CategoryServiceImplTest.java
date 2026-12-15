package com.exoverse.topics.category.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.exoverse.topics.category.api.dto.CategorySummaryDto;
import com.exoverse.topics.category.repository.CategorySummaryRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategorySummaryRepository repository;

    @Test
    void wrapsTheRepositoryListInOrderWithOneQuery() {
        List<CategorySummaryDto> rows = List.of(
                new CategorySummaryDto("syn-first", "Synthetic first", 2),
                new CategorySummaryDto("syn-empty", "Synthetic empty", 0));
        when(repository.findAllWithPublishedTopicCounts()).thenReturn(rows);

        assertThat(new CategoryServiceImpl(repository).listCategories().items()).containsExactlyElementsOf(rows);
        verify(repository).findAllWithPublishedTopicCounts();
        verifyNoMoreInteractions(repository);
    }

    @Test
    void noCategoriesGivesAnEmptyListNotAnError() {
        when(repository.findAllWithPublishedTopicCounts()).thenReturn(List.of());

        assertThat(new CategoryServiceImpl(repository).listCategories().items()).isEmpty();
    }
}
