package com.exoverse.topics.service;

import com.exoverse.experiences.service.ExperienceService;
import com.exoverse.topics.api.dto.KeyPropertyDto;
import com.exoverse.topics.api.dto.TopicDetailDto;
import com.exoverse.topics.domain.Topic;
import com.exoverse.topics.domain.TopicMeasurement;
import com.exoverse.topics.mapper.TopicMapper;
import com.exoverse.topics.repository.DiscoveryEventRepository;
import com.exoverse.topics.repository.TopicMeasurementRepository;
import com.exoverse.topics.repository.TopicRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Read-only use case behind {@code GET /api/v1/topics/{slug}}. Mapping happens inside the
 * transaction because lazy associations (sources) can only be read while it is open.
 *
 * <p>The rules, from v0.3 section 23: code never chooses a primary measurement (a reviewer
 * does), nothing is averaged, and a property with no published primary is simply left out.
 * The experience summary comes from the Experiences module's public service, never its tables.
 */
@Service
@Transactional(readOnly = true)
public class TopicServiceImpl implements TopicService {

    private static final Logger log = LoggerFactory.getLogger(TopicServiceImpl.class);

    private final TopicRepository topics;
    private final TopicMeasurementRepository measurements;
    private final DiscoveryEventRepository events;
    private final ExperienceService experiences;
    private final TopicMapper mapper;

    public TopicServiceImpl(TopicRepository topics, TopicMeasurementRepository measurements,
            DiscoveryEventRepository events, ExperienceService experiences, TopicMapper mapper) {
        this.topics = topics;
        this.measurements = measurements;
        this.events = events;
        this.experiences = experiences;
        this.mapper = mapper;
    }

    @Override
    public TopicDetailDto getBySlug(String slug) {
        Topic topic = topics.findPublishedBySlug(slug).orElseThrow(() -> new TopicNotFoundException(slug));
        List<KeyPropertyDto> keyProperties =
                keyProperties(topic, measurements.findCurrentPublishedByTopicId(topic.getId()));
        return mapper.toDetail(topic, keyProperties, events.findTimelineByTopicId(topic.getId()),
                experiences.findPublishedSummaryByTopicId(topic.getId()).orElse(null));
    }

    /**
     * One entry per property: the row marked primary, plus the number of current published rows
     * (primary and alternates). The input is already in display order and that order is kept.
     */
    private List<KeyPropertyDto> keyProperties(Topic topic, List<TopicMeasurement> currentRows) {
        Map<Long, List<TopicMeasurement>> byProperty = new LinkedHashMap<>();
        for (TopicMeasurement row : currentRows) {
            byProperty.computeIfAbsent(row.getProperty().getId(), id -> new ArrayList<>()).add(row);
        }
        return byProperty.values().stream()
                .map(rows -> toKeyProperty(topic, rows))
                .filter(Objects::nonNull)
                .toList();
    }

    private KeyPropertyDto toKeyProperty(Topic topic, List<TopicMeasurement> rows) {
        List<TopicMeasurement> primaries = rows.stream().filter(TopicMeasurement::isPrimary).toList();
        if (primaries.size() != 1) {
            log.warn("Topic '{}' property '{}' has {} published rows but {} primaries; leaving it out",
                    topic.getSlug(), rows.get(0).getProperty().getKey(), rows.size(), primaries.size());
            return null;
        }
        return mapper.toKeyProperty(primaries.get(0), rows.size());
    }
}
