package com.exoverse.topics.search.service;

import com.exoverse.topics.search.api.dto.TopicSearchPageDto;

/**
 * Read-only use case behind {@code GET /api/v1/topics/search} (Milestone F3.2).
 *
 * <p>Settled F3.2 decisions:
 * <ul>
 *   <li>{@code query} is trimmed before validation and must have 2 to 80 characters; {@code page >= 0};
 *       {@code size} in 1..50 (Blueprint v0.3 section 7).
 *   <li>Only {@code PUBLISHED} topics are searchable; {@code DRAFT} and {@code RETIRED} topics are
 *       invisible even when their aliases match.
 *   <li>Searchable text: {@code topic.name} and {@code topic_alias.alias} use FULLTEXT plus escaped
 *       prefix {@code LIKE}; {@code topic.short_description} is FULLTEXT-only;
 *       {@code long_description} is excluded. Terms under the FULLTEXT minimum token length (3)
 *       that appear only in {@code short_description} do not match.
 *   <li>Category and evidence filters belong to M4.
 *   <li>Ranking is deterministic (owner-approved decision, since Blueprint v0.3 prescribes no
 *       formula): exact alias match, exact name match, {@code NATURAL LANGUAGE MODE} FULLTEXT
 *       relevance, escaped {@code LIKE} prefix match, then {@code name ASC} and {@code slug ASC}.
 * </ul>
 */
public interface TopicSearchService {

    TopicSearchPageDto search(String query, int page, int size);
}
