package com.exoverse.topics.search.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.exoverse.topics.api.dto.CategoryDto;
import com.exoverse.common.domain.EvidenceLabel;
import com.exoverse.topics.domain.ResearchStatus;
import com.exoverse.topics.search.api.dto.TopicSearchItemDto;
import com.exoverse.topics.search.api.dto.TopicSearchPageDto;
import com.exoverse.topics.search.repository.TopicSearchRepository;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;

class TopicSearchServiceTest {

    private TopicSearchRepository repository;
    private TopicSearchServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(TopicSearchRepository.class);
        service = new TopicSearchServiceImpl(repository);
    }

    private static TopicSearchItemDto item(String slug) {
        return new TopicSearchItemDto(
                slug,
                "Name " + slug,
                new CategoryDto("exoplanets", "Exoplanets"),
                "Synthetic hook",
                EvidenceLabel.OBSERVED,
                ResearchStatus.NONE);
    }

    @Test
    void trimsQueryBeforePassingToRepositoryAndSkipsCountOnUnderfullFirstPage() {
        TopicSearchItemDto hit = item("synthetic-planet");
        when(repository.findPage("trappist", "trappist%", 20, 0L)).thenReturn(List.of(hit));

        TopicSearchPageDto page = service.search("  trappist \t\n", 0, 20);

        assertThat(page.items()).containsExactly(hit);
        assertThat(page.page()).isZero();
        assertThat(page.size()).isEqualTo(20);
        assertThat(page.totalItems()).isEqualTo(1L);
        assertThat(page.totalPages()).isEqualTo(1);
        verify(repository, never()).countMatching(anyString(), anyString());
    }

    @Test
    void repositoryReceivesNormalizedQueryAndPrefixForNonBreakingSpaceWrappedInput() {
        when(repository.findPage("ab", "ab%", 20, 0L)).thenReturn(List.of(item("synthetic-ab")));

        TopicSearchPageDto page = service.search("\u00A0ab\u00A0", 0, 20);

        assertThat(page.items()).hasSize(1);
        verify(repository).findPage("ab", "ab%", 20, 0L);
        verify(repository, never()).countMatching(anyString(), anyString());
    }

    @Test
    void nonBreakingSpaceOnlyQueryIsRejectedWithoutTouchingRepository() {
        assertThatThrownBy(() -> service.search("\u00A0\u00A0", 0, 20))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(repository);
    }

    @Test
    void emptyFirstPageReturnsZeroTotalsWithoutRunningCountQuery() {
        when(repository.findPage("unknown", "unknown%", 20, 0L)).thenReturn(List.of());

        TopicSearchPageDto page = service.search("unknown", 0, 20);

        assertThat(page.items()).isEmpty();
        assertThat(page.totalItems()).isZero();
        assertThat(page.totalPages()).isZero();
        verify(repository, never()).countMatching(anyString(), anyString());
    }

    @Test
    void runsCountQueryWhenPageIsFullAndComputesCeilingTotalPages() {
        List<TopicSearchItemDto> two = List.of(item("p1"), item("p2"));
        when(repository.findPage("planet", "planet%", 2, 0L)).thenReturn(two);
        when(repository.countMatching("planet", "planet%")).thenReturn(5L);

        TopicSearchPageDto page = service.search("planet", 0, 2);

        assertThat(page.items()).hasSize(2);
        assertThat(page.totalItems()).isEqualTo(5L);
        assertThat(page.totalPages()).isEqualTo(3);
    }

    @Test
    void derivesTotalFromOffsetWhenLaterPageIsNonEmptyAndUnderfull() {
        List<TopicSearchItemDto> last = List.of(item("p5"));
        when(repository.findPage("planet", "planet%", 2, 4L)).thenReturn(last);

        TopicSearchPageDto page = service.search("planet", 2, 2);

        assertThat(page.totalItems()).isEqualTo(5L);
        assertThat(page.totalPages()).isEqualTo(3);
        verify(repository, never()).countMatching(anyString(), anyString());
    }

    @Test
    void runsCountQueryWhenRequestedPageIsPastTheEnd() {
        when(repository.findPage("planet", "planet%", 2, 10L)).thenReturn(List.of());
        when(repository.countMatching("planet", "planet%")).thenReturn(5L);

        TopicSearchPageDto page = service.search("planet", 5, 2);

        assertThat(page.items()).isEmpty();
        assertThat(page.page()).isEqualTo(5);
        assertThat(page.totalItems()).isEqualTo(5L);
        assertThat(page.totalPages()).isEqualTo(3);
    }

    @Test
    void computesLargePageOffsetInLongWithoutIntegerOverflow() {
        long expectedOffset = (long) Integer.MAX_VALUE * 50L;
        when(repository.findPage("planet", "planet%", 50, expectedOffset)).thenReturn(List.of());
        when(repository.countMatching("planet", "planet%")).thenReturn(0L);

        TopicSearchPageDto page = service.search("planet", Integer.MAX_VALUE, 50);

        assertThat(page.items()).isEmpty();
        verify(repository).findPage("planet", "planet%", 50, expectedOffset);
    }

    @ParameterizedTest
    @CsvSource({
            "trappist,trappist%",
            "100%,100!%%",
            "a_b,a!_b%",
            "wow!,wow!!%",
            "!%_,!!!%!_%",
            "TRAPPIST-1 e,TRAPPIST-1 e%"
    })
    void escapesSqlLikeWildcardsAndEscapeCharacter(String raw, String expectedPrefix) {
        assertThat(TopicSearchServiceImpl.toEscapedLikePrefix(raw)).isEqualTo(expectedPrefix);
    }

    @Test
    void rejectsNullQuery() {
        assertThatThrownBy(() -> service.search(null, 0, 20))
                .isInstanceOf(NullPointerException.class);
        verifyNoInteractions(repository);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "\t\n", "a", " a "})
    void rejectsBlankOrTooShortQuery(String invalid) {
        assertThatThrownBy(() -> service.search(invalid, 0, 20))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(repository);
    }

    @Test
    void rejectsQueryLongerThanEightyCharactersAfterTrimming() {
        String eightyOne = "a".repeat(81);
        assertThatThrownBy(() -> service.search(eightyOne, 0, 20))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(repository);
    }

    @Test
    void acceptsBoundaryTwoAndEightyCharacterQueries() {
        String two = "io";
        String eighty = "a".repeat(80);
        when(repository.findPage(anyString(), anyString(), anyInt(), anyLong())).thenReturn(List.of());

        assertThat(service.search("  " + two + "  ", 0, 20).items()).isEmpty();
        assertThat(service.search(" " + eighty + " ", 0, 20).items()).isEmpty();
    }

    @Test
    void rejectsOutOfRangePageAndSize() {
        assertThatThrownBy(() -> service.search("mars", -1, 20))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.search("mars", 0, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.search("mars", 0, 51))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(repository);
    }

    @Test
    void exactMultipleOfPageSizeComputesTotalPagesWithoutExtraPage() {
        List<TopicSearchItemDto> twenty = IntStream.range(0, 20)
                .mapToObj(i -> item("p-" + i))
                .toList();
        when(repository.findPage("star", "star%", 20, 0L)).thenReturn(twenty);
        when(repository.countMatching("star", "star%")).thenReturn(40L);

        TopicSearchPageDto page = service.search("star", 0, 20);

        assertThat(page.totalItems()).isEqualTo(40L);
        assertThat(page.totalPages()).isEqualTo(2);
    }
}
