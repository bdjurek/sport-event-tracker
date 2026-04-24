package com.djaka.sporteventtracker.events.domain;

import java.util.Set;

public interface EventStatusRepository {

    void save(EventStatus eventStatus);

    Set<String> findLiveEventIds();

}
