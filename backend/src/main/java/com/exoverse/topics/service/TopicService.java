package com.exoverse.topics.service;

import com.exoverse.topics.api.dto.TopicDetailDto;

public interface TopicService {

    /**
     * The published topic with the primary measurement of each of its properties.
     *
     * <p>Settled F3.1 decisions:
     * <ul>
     *   <li>The read path does not filter by verification status. It serves only PUBLISHED topics and
     *       current (published, non-superseded) measurements. Source verification is enforced where
     *       data enters: the V2 seed validation in F3.1, the publishing service from M5.
     *   <li>{@code hook} is the topic's short description and {@code overview} its long one.
     *   <li>{@code agreement} is SINGLE for exactly one current published measurement of a property,
     *       and null for more until M5 implements the comparison.
     *   <li>A property without a published primary measurement is omitted from {@code keyProperties};
     *       the service never picks a primary and never substitutes a value.
     * </ul>
     *
     * @throws TopicNotFoundException if no published topic has this slug
     */
    TopicDetailDto getBySlug(String slug);
}
