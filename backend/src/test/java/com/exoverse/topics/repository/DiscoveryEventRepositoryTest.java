package com.exoverse.topics.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.exoverse.support.AbstractDatabaseTest;
import com.exoverse.support.SchemaFixture;
import com.exoverse.topics.domain.DiscoveryEvent;
import com.exoverse.topics.domain.EventType;
import java.sql.Date;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class DiscoveryEventRepositoryTest extends AbstractDatabaseTest {

    @Autowired
    private DiscoveryEventRepository events;

    private long event(SchemaFixture db, long topic, Object... keyValues) {
        Object[] base = {"topic_id", topic, "event_type", "DETECTION", "description", "An event"};
        Object[] all = new Object[base.length + keyValues.length];
        System.arraycopy(base, 0, all, 0, base.length);
        System.arraycopy(keyValues, 0, all, base.length, keyValues.length);
        return db.insert("discovery_event", all);
    }

    @Test
    void mapsAYearOnlyEventWithItsSource() {
        SchemaFixture db = db();
        long topic = db.topic();
        long source = db.source();
        event(db, topic, "event_year", 2017, "description", "Seven planets announced", "source_id", source);

        DiscoveryEvent loaded = events.findTimelineByTopicId(topic).get(0);

        assertThat(loaded.getEventYear()).isEqualTo(2017);
        assertThat(loaded.getEventDate()).isNull();
        assertThat(loaded.getEventType()).isEqualTo(EventType.DETECTION);
        assertThat(loaded.getDescription()).isEqualTo("Seven planets announced");
        assertThat(loaded.getSource()).isNotNull();
        assertThat(loaded.getSource().getReferenceLabel()).isEqualTo("Author et al. 2020");
    }

    @Test
    void mapsADateOnlyEventWithoutASource() {
        SchemaFixture db = db();
        long topic = db.topic();
        event(db, topic, "event_date", Date.valueOf("2017-02-22"), "event_type", "OBSERVATION");

        DiscoveryEvent loaded = events.findTimelineByTopicId(topic).get(0);

        assertThat(loaded.getEventYear()).isNull();
        assertThat(loaded.getEventDate()).hasToString("2017-02-22");
        assertThat(loaded.getEventType()).isEqualTo(EventType.OBSERVATION);
        assertThat(loaded.getSource()).isNull();
    }

    @Test
    void ordersChronologicallyWhetherTheEventHasAYearOrOnlyADate() {
        SchemaFixture db = db();
        long topic = db.topic();
        long third = event(db, topic, "event_year", 2021);
        long first = event(db, topic, "event_year", 2016);
        long second = event(db, topic, "event_date", Date.valueOf("2017-02-22"));

        assertThat(events.findTimelineByTopicId(topic)).extracting(DiscoveryEvent::getId)
                .containsExactly(first, second, third);
    }

    @Test
    void onlyReturnsEventsOfTheRequestedTopic() {
        SchemaFixture db = db();
        long mine = db.topic();
        long other = db.topic();
        long own = event(db, mine, "event_year", 2017);
        event(db, other, "event_year", 2018);

        assertThat(events.findTimelineByTopicId(mine)).extracting(DiscoveryEvent::getId).containsExactly(own);
        assertThat(events.findTimelineByTopicId(db.topic())).isEmpty();
    }

    @Test
    void loadingTheTimelineWithSourcesUsesASingleStatement() {
        SchemaFixture db = db();
        long topic = db.topic();
        for (int i = 0; i < 4; i++) {
            event(db, topic, "event_year", 2010 + i, "source_id", db.source());
        }
        statistics().clear();

        List<DiscoveryEvent> timeline = events.findTimelineByTopicId(topic);
        timeline.forEach(e -> assertThat(e.getSource().getTitle()).isNotNull());

        assertThat(timeline).hasSize(4);
        assertThat(statistics().getPrepareStatementCount()).isEqualTo(1);
    }
}
