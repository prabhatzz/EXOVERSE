package com.exoverse.topics.repository;

import com.exoverse.topics.domain.DiscoveryEvent;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DiscoveryEventRepository extends JpaRepository<DiscoveryEvent, Long> {

    /** A topic's events in chronological order, with sources, in one statement. */
    @Query("""
            select e from DiscoveryEvent e
            left join fetch e.source
            where e.topic.id = :topicId
            order by coalesce(e.eventYear, year(e.eventDate)), e.eventDate, e.id
            """)
    List<DiscoveryEvent> findTimelineByTopicId(@Param("topicId") Long topicId);
}
