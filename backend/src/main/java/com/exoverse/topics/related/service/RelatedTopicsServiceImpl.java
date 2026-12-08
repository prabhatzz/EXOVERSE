package com.exoverse.topics.related.service;

import com.exoverse.topics.related.api.dto.RelatedTopicsDto;
import com.exoverse.topics.related.repository.RelatedTopicsRepository;
import com.exoverse.topics.service.TopicNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RelatedTopicsServiceImpl implements RelatedTopicsService {

    public static final int DEFAULT_LIMIT = 10;
    public static final int MAX_LIMIT = 25;

    private final RelatedTopicsRepository repository;

    public RelatedTopicsServiceImpl(RelatedTopicsRepository repository) {
        this.repository = repository;
    }

    /** Read-only so both queries see one consistent snapshot. */
    @Override
    @Transactional(readOnly = true)
    public RelatedTopicsDto findRelated(String slug, int limit) {
        if (limit < 1 || limit > MAX_LIMIT) {
            throw new IllegalArgumentException("limit must be between 1 and " + MAX_LIMIT);
        }
        long topicId = repository.findPublishedTopicId(slug).orElseThrow(() -> new TopicNotFoundException(slug));
        return new RelatedTopicsDto(repository.findRelated(topicId, limit));
    }
}
