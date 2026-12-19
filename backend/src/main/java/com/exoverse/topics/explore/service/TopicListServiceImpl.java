package com.exoverse.topics.explore.service;

import com.exoverse.common.domain.EvidenceLabel;
import com.exoverse.common.exception.InvalidRequestParameterException;
import com.exoverse.topics.explore.repository.TopicListRepository;
import com.exoverse.topics.search.api.dto.TopicSearchItemDto;
import com.exoverse.topics.search.api.dto.TopicSearchPageDto;
import com.exoverse.topics.search.service.TopicSearchServiceImpl;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TopicListServiceImpl implements TopicListService {

    /** The validation message for a well-formed collection slug that no collection has. */
    public static final String UNKNOWN_CATEGORY_MESSAGE = "must be the slug of an existing collection";

    private final TopicListRepository topicListRepository;

    public TopicListServiceImpl(TopicListRepository topicListRepository) {
        this.topicListRepository = topicListRepository;
    }

    /**
     * Usually one query. The category's existence is checked only when the page comes back empty, and
     * the total is counted only when it cannot be worked out from the page itself (the same rule as search).
     */
    @Override
    @Transactional(readOnly = true)
    public TopicSearchPageDto list(@Nullable String categorySlug, @Nullable EvidenceLabel evidence, int page, int size) {
        if (page < 0) {
            throw new IllegalArgumentException("page must be greater than or equal to 0");
        }
        if (size < 1 || size > TopicSearchServiceImpl.MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("size must be between 1 and " + TopicSearchServiceImpl.MAX_PAGE_SIZE);
        }

        long offset = (long) page * size;
        List<TopicSearchItemDto> items = topicListRepository.findPublishedPage(categorySlug, evidence, size, offset);
        if (items.isEmpty() && categorySlug != null && !topicListRepository.categoryExists(categorySlug)) {
            throw new InvalidRequestParameterException("category", UNKNOWN_CATEGORY_MESSAGE);
        }

        long totalItems;
        if (page == 0 && items.size() < size) {
            totalItems = items.size();
        } else if (page > 0 && !items.isEmpty() && items.size() < size) {
            totalItems = offset + items.size();
        } else {
            totalItems = topicListRepository.countPublished(categorySlug, evidence);
        }

        int totalPages = totalItems == 0 ? 0 : (int) ((totalItems + size - 1) / size);
        return new TopicSearchPageDto(items, page, size, totalItems, totalPages);
    }
}
