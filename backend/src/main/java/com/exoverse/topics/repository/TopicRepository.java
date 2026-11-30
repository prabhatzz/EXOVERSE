package com.exoverse.topics.repository;

import com.exoverse.topics.domain.Topic;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TopicRepository extends JpaRepository<Topic, Long> {

    /**
     * A PUBLISHED topic with its category in one statement (join fetch avoids the N+1 problem
     * of lazily loading the category afterwards). DRAFT and RETIRED topics are never returned.
     */
    @Query("""
            select t from Topic t
            join fetch t.category
            where t.slug = :slug and t.publicationStatus = com.exoverse.topics.domain.PublicationStatus.PUBLISHED
            """)
    Optional<Topic> findPublishedBySlug(@Param("slug") String slug);
}
