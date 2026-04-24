package com.djaka.sporteventtracker.events.domain;

import reactor.core.publisher.Mono;

public interface EventScorePublisher {

    Mono<Void> publishEventScore(EventScore eventScore);

}
