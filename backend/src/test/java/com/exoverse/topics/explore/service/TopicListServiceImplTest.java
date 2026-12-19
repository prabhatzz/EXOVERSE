package com.exoverse.topics.explore.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.exoverse.common.domain.EvidenceLabel;
import com.exoverse.common.exception.InvalidRequestParameterException;
import com.exoverse.topics.api.dto.CategoryDto;
import com.exoverse.topics.domain.ResearchStatus;
import com.exoverse.topics.explore.repository.TopicListRepository;
import com.exoverse.topics.search.api.dto.TopicSearchItemDto;
import com.exoverse.topics.search.api.dto.TopicSearchPageDto;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** All values are synthetic test fixtures. */
@ExtendWith(MockitoExtension.class)
class TopicListServiceImplTest {

    @Mock
    private TopicListRepository repository;

    @InjectMocks
    private TopicListServiceImpl service;

    private static List<TopicSearchItemDto> items(int count) {
        return IntStream.range(0, count).mapToObj(i -> new TopicSearchItemDto("syn-" + i, "Synthetic " + i,
                new CategoryDto("syn-cat", "Synthetic category"), null, EvidenceLabel.OBSERVED, ResearchStatus.NONE))
                .toList();
    }

    @Test
    void aShortFirstPageNeedsOneQueryAndNoCount() {
        when(repository.findPublishedPage("syn-cat", null, 20, 0L)).thenReturn(items(3));

        TopicSearchPageDto page = service.list("syn-cat", null, 0, 20);

        assertThat(page.items()).hasSize(3);
        assertThat(page).extracting(TopicSearchPageDto::page, TopicSearchPageDto::size,
                TopicSearchPageDto::totalItems, TopicSearchPageDto::totalPages).containsExactly(0, 20, 3L, 1);
        verify(repository).findPublishedPage("syn-cat", null, 20, 0L);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void aFullPageCountsTheTotal() {
        when(repository.findPublishedPage(null, null, 2, 0L)).thenReturn(items(2));
        when(repository.countPublished(null, null)).thenReturn(5L);

        TopicSearchPageDto page = service.list(null, null, 0, 2);

        assertThat(page.totalItems()).isEqualTo(5);
        assertThat(page.totalPages()).isEqualTo(3);
        verify(repository, never()).categoryExists(any());
    }

    @Test
    void aShortLaterPageWorksOutTheTotalFromTheOffset() {
        when(repository.findPublishedPage(null, null, 2, 4L)).thenReturn(items(1));

        TopicSearchPageDto page = service.list(null, null, 2, 2);

        assertThat(page.totalItems()).isEqualTo(5);
        assertThat(page.totalPages()).isEqualTo(3);
        verify(repository).findPublishedPage(null, null, 2, 4L);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void anUnknownCategoryIsAnInvalidCategoryParameter() {
        when(repository.findPublishedPage("syn-unknown", null, 20, 0L)).thenReturn(List.of());
        when(repository.categoryExists("syn-unknown")).thenReturn(false);

        assertThatThrownBy(() -> service.list("syn-unknown", null, 0, 20))
                .isInstanceOfSatisfying(InvalidRequestParameterException.class, ex -> {
                    assertThat(ex.getField()).isEqualTo("category");
                    assertThat(ex.getMessage()).isEqualTo("must be the slug of an existing collection");
                });
        verify(repository, never()).countPublished(any(), any());
    }

    @Test
    void anUnknownCategoryIsAnInvalidCategoryParameterOnAnyPage() {
        when(repository.findPublishedPage("syn-unknown", null, 20, 60L)).thenReturn(List.of());
        when(repository.categoryExists("syn-unknown")).thenReturn(false);

        assertThatThrownBy(() -> service.list("syn-unknown", null, 3, 20))
                .isInstanceOfSatisfying(InvalidRequestParameterException.class,
                        ex -> assertThat(ex.getField()).isEqualTo("category"));
    }

    @Test
    void aKnownCategoryWithoutPublishedTopicsIsAnEmptyPage() {
        when(repository.findPublishedPage("syn-empty", null, 20, 0L)).thenReturn(List.of());
        when(repository.categoryExists("syn-empty")).thenReturn(true);

        TopicSearchPageDto page = service.list("syn-empty", null, 0, 20);

        assertThat(page.items()).isEmpty();
        assertThat(page.totalItems()).isZero();
        assertThat(page.totalPages()).isZero();
    }

    @Test
    void aPagePastTheEndOfAKnownCategoryIsEmptyWithTheRealTotal() {
        when(repository.findPublishedPage("syn-cat", null, 20, 100L)).thenReturn(List.of());
        when(repository.categoryExists("syn-cat")).thenReturn(true);
        when(repository.countPublished("syn-cat", null)).thenReturn(7L);

        TopicSearchPageDto page = service.list("syn-cat", null, 5, 20);

        assertThat(page.items()).isEmpty();
        assertThat(page.totalItems()).isEqualTo(7);
        assertThat(page.totalPages()).isEqualTo(1);
    }

    @Test
    void anEmptyUnfilteredListNeverChecksACategory() {
        when(repository.findPublishedPage(null, null, 20, 0L)).thenReturn(List.of());

        assertThat(service.list(null, null, 0, 20).items()).isEmpty();
        verify(repository, never()).categoryExists(any());
    }

    @Test
    void rejectsOutOfRangePageAndSizeWithoutQuerying() {
        assertThatThrownBy(() -> service.list(null, null, -1, 20)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.list(null, null, 0, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.list(null, null, 0, 51)).isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(repository);
    }

    @Test
    void theOffsetOfAHighPageDoesNotOverflow() {
        when(repository.findPublishedPage(any(), any(), anyInt(), anyLong())).thenReturn(List.of());

        service.list(null, null, Integer.MAX_VALUE, 50);

        verify(repository).findPublishedPage(null, null, 50, (long) Integer.MAX_VALUE * 50);
    }

    // ---- the evidence filter ----------------------------------------------------------------

    @Test
    void theEvidenceFilterReachesBothThePageAndTheCount() {
        when(repository.findPublishedPage("syn-cat", EvidenceLabel.HYPOTHESIS, 2, 0L)).thenReturn(items(2));
        when(repository.countPublished("syn-cat", EvidenceLabel.HYPOTHESIS)).thenReturn(3L);

        TopicSearchPageDto page = service.list("syn-cat", EvidenceLabel.HYPOTHESIS, 0, 2);

        assertThat(page.totalItems()).isEqualTo(3);
        assertThat(page.totalPages()).isEqualTo(2);
        verify(repository).findPublishedPage("syn-cat", EvidenceLabel.HYPOTHESIS, 2, 0L);
        verify(repository).countPublished("syn-cat", EvidenceLabel.HYPOTHESIS);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void aKnownCategoryWithNoTopicsOfThatEvidenceLabelIsAnEmptyPageNotA404() {
        when(repository.findPublishedPage("syn-cat", EvidenceLabel.SPECULATIVE, 20, 0L)).thenReturn(List.of());
        when(repository.categoryExists("syn-cat")).thenReturn(true);

        TopicSearchPageDto page = service.list("syn-cat", EvidenceLabel.SPECULATIVE, 0, 20);

        assertThat(page.items()).isEmpty();
        assertThat(page.totalItems()).isZero();
    }

    @Test
    void anUnknownCategoryIsStillAnInvalidCategoryParameterWhenAnEvidenceLabelIsGiven() {
        when(repository.findPublishedPage("syn-unknown", EvidenceLabel.OBSERVED, 20, 0L)).thenReturn(List.of());
        when(repository.categoryExists("syn-unknown")).thenReturn(false);

        assertThatThrownBy(() -> service.list("syn-unknown", EvidenceLabel.OBSERVED, 0, 20))
                .isInstanceOfSatisfying(InvalidRequestParameterException.class,
                        ex -> assertThat(ex.getField()).isEqualTo("category"));
    }

    @Test
    void anEmptyEvidenceOnlyListNeverChecksACategory() {
        when(repository.findPublishedPage(null, EvidenceLabel.ESTABLISHED, 20, 0L)).thenReturn(List.of());

        assertThat(service.list(null, EvidenceLabel.ESTABLISHED, 0, 20).totalItems()).isZero();
        verify(repository, never()).categoryExists(any());
    }
}
