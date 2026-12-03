package com.exoverse.topics.search.service;

import com.exoverse.topics.search.api.dto.TopicSearchItemDto;
import com.exoverse.topics.search.api.dto.TopicSearchPageDto;
import com.exoverse.topics.search.repository.TopicSearchRepository;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TopicSearchServiceImpl implements TopicSearchService {

    public static final int MAX_PAGE_SIZE = 50;

    private final TopicSearchRepository topicSearchRepository;

    public TopicSearchServiceImpl(TopicSearchRepository topicSearchRepository) {
        this.topicSearchRepository = topicSearchRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public TopicSearchPageDto search(String query, int page, int size) {
        Objects.requireNonNull(query, "query must not be null");
        String trimmed = SearchQueryNormalizer.normalize(query);
        if (!SearchQueryNormalizer.hasValidLength(trimmed)) {
            throw new IllegalArgumentException("query must contain 2 to 80 characters after trimming");
        }
        if (page < 0) {
            throw new IllegalArgumentException("page must be greater than or equal to 0");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("size must be between 1 and " + MAX_PAGE_SIZE);
        }

        String prefix = toEscapedLikePrefix(trimmed);
        long offset = (long) page * size;
        List<TopicSearchItemDto> items = topicSearchRepository.findPage(trimmed, prefix, size, offset);

        long totalItems;
        if (page == 0 && items.size() < size) {
            totalItems = items.size();
        } else if (page > 0 && !items.isEmpty() && items.size() < size) {
            totalItems = offset + items.size();
        } else {
            totalItems = topicSearchRepository.countMatching(trimmed, prefix);
        }

        int totalPages = totalItems == 0 ? 0 : (int) ((totalItems + size - 1) / size);
        return new TopicSearchPageDto(items, page, size, totalItems, totalPages);
    }

    /**
     * Escapes SQL {@code LIKE} wildcards ({@code '%'}, {@code '_'}) and the escape character itself
     * ({@code '!'}) before appending the trailing prefix wildcard {@code '%'} (Blueprint v0.3
     * section 9 commit note on escaping LIKE wildcards).
     */
    static String toEscapedLikePrefix(String query) {
        StringBuilder sb = new StringBuilder(query.length() + 4);
        for (int i = 0; i < query.length(); i++) {
            char c = query.charAt(i);
            if (c == '!' || c == '%' || c == '_') {
                sb.append('!').append(c);
            } else {
                sb.append(c);
            }
        }
        sb.append('%');
        return sb.toString();
    }
}
