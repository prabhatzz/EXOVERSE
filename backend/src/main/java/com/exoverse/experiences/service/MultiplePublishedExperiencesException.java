package com.exoverse.experiences.service;

/**
 * A topic is linked to more than one PUBLISHED experience. The schema cannot forbid this
 * ({@code experience_topic} is many-to-many and the status lives on {@code experience}), but the
 * Topic Detail contract has room for only one, and code never picks between them. This is a
 * data-integrity failure, not a client error: it is deliberately not a
 * {@link com.exoverse.common.exception.ResourceNotFoundException}, so the API answers 500.
 *
 * <p><b>Handoff to the experience seed loader (F3.6 Slice 3):</b> the loader must reject any bundle
 * that would leave more than one PUBLISHED experience linked to the same topic, so this exception
 * can never be reached through supported imports.
 */
public class MultiplePublishedExperiencesException extends IllegalStateException {

    private final long topicId;

    public MultiplePublishedExperiencesException(long topicId) {
        super("Topic id " + topicId + " is linked to more than one published experience;"
                + " at most one is allowed.");
        this.topicId = topicId;
    }

    public long getTopicId() {
        return topicId;
    }
}
