package com.exoverse.topics.repository;

import com.exoverse.topics.domain.TopicMeasurement;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TopicMeasurementRepository extends JpaRepository<TopicMeasurement, Long> {

    /**
     * Every current published measurement of a topic (the primary and any published alternates),
     * with its property and source, in one statement. Superseded, retired and draft rows are
     * excluded. The service chooses the primary row and counts the rest; this query never picks.
     */
    @Query("""
            select m from TopicMeasurement m
            join fetch m.property p
            join fetch m.source
            where m.topic.id = :topicId
              and m.publicationStatus = com.exoverse.topics.domain.PublicationStatus.PUBLISHED
              and m.supersededById is null
            order by p.displayOrder, p.id, m.id
            """)
    List<TopicMeasurement> findCurrentPublishedByTopicId(@Param("topicId") Long topicId);
}
