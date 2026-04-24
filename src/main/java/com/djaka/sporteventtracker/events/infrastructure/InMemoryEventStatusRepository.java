package com.djaka.sporteventtracker.events.infrastructure;

import com.djaka.sporteventtracker.events.domain.EventStatus;
import com.djaka.sporteventtracker.events.domain.EventStatusRepository;
import org.springframework.stereotype.Repository;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Repository
public class InMemoryEventStatusRepository implements EventStatusRepository {

    private final ConcurrentHashMap<String, EventStatus> events = new ConcurrentHashMap<>();

    @Override
    public void save(EventStatus event) {
        events.put(event.id(), event);
    }

    @Override
    public Set<String> findLiveEventIds() {
        return events.values()
            .stream()
            .filter(EventStatus::isLive)
            .map(EventStatus::id)
            .collect(Collectors.toSet());
    }

}
