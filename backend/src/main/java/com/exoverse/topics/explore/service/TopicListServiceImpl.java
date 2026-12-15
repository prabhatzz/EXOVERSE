package com.exoverse.topics.explore.service;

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
    public TopicSearchPageDto list(@Nullable String categorySlug, int page, int size) {
        if (page < 0) {
            throw new IllegalArgumentException("page must be greater than or equal to 0");
        }
        if (size < 1 || size > TopicSearchServiceImpl.MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("size must be between 1 and " + TopicSearchServiceImpl.MAX_PAGE_SIZE);
        }

        long offset = (long) page * size;
        List<TopicSearchItemDto> items = topicListRepository.findPublishedPage(categorySlug, size, offset);
        if (items.isEmpty() && categorySlug != null && !topicListRepository.categoryExists(categorySlug)) {
            throw new CategoryNotFoundException(categorySlug);
        }

        long totalItems;
        if (page == 0 && items.size() < size) {
            totalItems = items.size();
        } else if (page > 0 && !items.isEmpty() && items.size() < size) {
            totalItems = offset + items.size();
        } else {
            totalItems = topicListRepository.countPublished(categorySlug);
        }

        int totalPages = totalItems == 0 ? 0 : (int) ((totalItems + size - 1) / size);
        return new TopicSearchPageDto(items, page, size, totalItems, totalPages);
    }
}
