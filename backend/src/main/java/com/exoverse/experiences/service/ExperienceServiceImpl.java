package com.exoverse.experiences.service;

import com.exoverse.experiences.api.dto.ExperienceDetailDto;
import com.exoverse.experiences.api.dto.ExperienceSummaryDto;
import com.exoverse.experiences.repository.ExperienceRepository;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExperienceServiceImpl implements ExperienceService {

    private static final Logger log = LoggerFactory.getLogger(ExperienceServiceImpl.class);

    private final ExperienceRepository repository;

    public ExperienceServiceImpl(ExperienceRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public ExperienceDetailDto getBySlug(String slug) {
        return repository.findPublishedBySlug(slug).orElseThrow(() -> new ExperienceNotFoundException(slug));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ExperienceSummaryDto> findPublishedSummaryByTopicId(long topicId) {
        List<ExperienceSummaryDto> published = repository.findPublishedSummariesByTopicId(topicId);
        if (published.size() > 1) {
            // Never choose one of them. Only the topic id is logged; the API response stays generic.
            log.error("Data integrity violation: topic id {} is linked to more than one published experience",
                    topicId);
            throw new MultiplePublishedExperiencesException(topicId);
        }
        return published.stream().findFirst();
    }
}
