package com.exoverse.support;

import com.exoverse.seed.SeedInvariantRules;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Source-verification rules for seeded data, as seen from tests. The queries live in one place,
 * {@link SeedInvariantRules}, which the seed loader also runs on its uncommitted state; this
 * class only runs them on a {@link JdbcTemplate}'s connection so existing tests keep their API.
 *
 * <p>Rules (F3.1): a PUBLISHED measurement is VERIFIED; the source of a PUBLISHED measurement is
 * VERIFIED; every source listed on a PUBLISHED topic is VERIFIED; every source cited by a
 * discovery event of a PUBLISHED topic is VERIFIED (the timeline shows it publicly). A source
 * that is UNVERIFIED or DISPUTED violates a rule. DRAFT and RETIRED measurements and topics
 * are not exposed, so they are out of scope.
 */
public final class SeedInvariants {

    public static final String PUBLISHED_MEASUREMENT_NOT_VERIFIED =
            SeedInvariantRules.PUBLISHED_MEASUREMENT_NOT_VERIFIED;
    public static final String PUBLISHED_MEASUREMENT_SOURCE_NOT_VERIFIED =
            SeedInvariantRules.PUBLISHED_MEASUREMENT_SOURCE_NOT_VERIFIED;
    public static final String PUBLISHED_TOPIC_SOURCE_NOT_VERIFIED =
            SeedInvariantRules.PUBLISHED_TOPIC_SOURCE_NOT_VERIFIED;
    public static final String PUBLISHED_TOPIC_EVENT_SOURCE_NOT_VERIFIED =
            SeedInvariantRules.PUBLISHED_TOPIC_EVENT_SOURCE_NOT_VERIFIED;

    private SeedInvariants() {
    }

    /** Every violated rule with a description of each offending row; empty when all rules hold. */
    public static Map<String, List<String>> violations(JdbcTemplate jdbc) {
        return jdbc.execute((java.sql.Connection connection) -> SeedInvariantRules.violations(connection));
    }
}
