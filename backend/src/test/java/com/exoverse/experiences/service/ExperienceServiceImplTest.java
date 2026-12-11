package com.exoverse.experiences.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.exoverse.experiences.api.dto.ExperienceDetailDto;
import com.exoverse.experiences.repository.ExperienceRepository;
import com.exoverse.common.domain.EvidenceLabel;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ExperienceServiceImplTest {

    @Mock
    private ExperienceRepository repository;

    private ExperienceServiceImpl service() {
        return new ExperienceServiceImpl(repository);
    }

    @Test
    void returnsThePublishedExperienceFromASingleRepositoryCall() {
        ExperienceDetailDto experience = new ExperienceDetailDto(
                "syn-viewer", "Synthetic viewer", "SYNTHETIC_TYPE", EvidenceLabel.HYPOTHESIS, null);
        when(repository.findPublishedBySlug("syn-viewer")).thenReturn(Optional.of(experience));

        assertThat(service().getBySlug("syn-viewer")).isSameAs(experience);
        verify(repository).findPublishedBySlug("syn-viewer");
        verifyNoMoreInteractions(repository);
    }

    @Test
    void aMissingOrUnpublishedExperienceThrowsExperienceNotFound() {
        when(repository.findPublishedBySlug("syn-missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service().getBySlug("syn-missing"))
                .isInstanceOf(ExperienceNotFoundException.class)
                .hasMessage("No published experience with slug 'syn-missing'.")
                .extracting(e -> ((ExperienceNotFoundException) e).getSlug())
                .isEqualTo("syn-missing");
        verify(repository).findPublishedBySlug("syn-missing");
        verifyNoMoreInteractions(repository);
    }
}
