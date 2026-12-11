package com.exoverse.experiences.service;

import com.exoverse.experiences.api.dto.ExperienceDetailDto;
import com.exoverse.experiences.repository.ExperienceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExperienceServiceImpl implements ExperienceService {

    private final ExperienceRepository repository;

    public ExperienceServiceImpl(ExperienceRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public ExperienceDetailDto getBySlug(String slug) {
        return repository.findPublishedBySlug(slug).orElseThrow(() -> new ExperienceNotFoundException(slug));
    }
}
