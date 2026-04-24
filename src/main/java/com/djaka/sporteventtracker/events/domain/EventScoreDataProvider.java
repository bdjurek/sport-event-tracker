package com.djaka.sporteventtracker.events.domain;

import reactor.core.publisher.Mono;

public interface EventScoreDataProvider {

    Mono<EventScore> fetchCurrentScore(String eventId);

}
