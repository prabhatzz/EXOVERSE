package com.exoverse.topics.related.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.exoverse.topics.related.api.dto.RelatedSourceDto;
import com.exoverse.topics.related.api.dto.RelatedTopicDto;
import com.exoverse.topics.related.api.dto.RelatedTopicsDto;
import com.exoverse.topics.related.repository.RelatedTopicsRepository;
import com.exoverse.topics.service.TopicNotFoundException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RelatedTopicsServiceImplTest {

    @Mock
    private RelatedTopicsRepository repository;

    private RelatedTopicsServiceImpl service() {
        return new RelatedTopicsServiceImpl(repository);
    }

    @Test
    void theApprovedBoundsAreTenByDefaultAndTwentyFiveAtMost() {
        assertThat(RelatedTopicsServiceImpl.DEFAULT_LIMIT).isEqualTo(10);
        assertThat(RelatedTopicsServiceImpl.MAX_LIMIT).isEqualTo(25);
    }

    @Test
    void resolvesThePublishedTopicOnceAndQueriesOnceWithTheLimit() {
        RelatedTopicDto item = new RelatedTopicDto("syn-b", "Synthetic B", "SYN_TYPE", "label", "Explanation.",
                new RelatedSourceDto("Ref", "Title", null, null, "https://example.invalid/x"));
        when(repository.findPublishedTopicId("syn-a")).thenReturn(Optional.of(7L));
        when(repository.findRelated(7L, 25)).thenReturn(List.of(item));

        RelatedTopicsDto result = service().findRelated("syn-a", 25);

        assertThat(result.items()).containsExactly(item);
        verify(repository).findPublishedTopicId("syn-a");
        verify(repository).findRelated(7L, 25);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void aTopicWithNoRelationshipsGivesAnEmptyListNotAnError() {
        when(repository.findPublishedTopicId("syn-a")).thenReturn(Optional.of(7L));
        when(repository.findRelated(7L, 10)).thenReturn(List.of());

        assertThat(service().findRelated("syn-a", 10).items()).isEmpty();
    }

    @Test
    void aMissingOrUnpublishedSourceTopicIsNotFoundAndNothingElseIsQueried() {
        when(repository.findPublishedTopicId("syn-missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service().findRelated("syn-missing", 10))
                .isInstanceOf(TopicNotFoundException.class)
                .hasMessageContaining("syn-missing");
        verify(repository).findPublishedTopicId("syn-missing");
        verifyNoMoreInteractions(repository);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 26, Integer.MAX_VALUE})
    void anOutOfBoundsLimitIsRejectedBeforeAnyQuery(int limit) {
        assertThatThrownBy(() -> service().findRelated("syn-a", limit))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("between 1 and 25");
        verifyNoInteractions(repository);
    }
}
