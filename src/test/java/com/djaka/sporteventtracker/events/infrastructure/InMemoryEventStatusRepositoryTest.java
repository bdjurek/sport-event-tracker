package com.djaka.sporteventtracker.events.infrastructure;

import com.djaka.sporteventtracker.events.domain.EventStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InMemoryEventStatusRepositoryTest {

    private InMemoryEventStatusRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryEventStatusRepository();
    }

    @Test
    void shouldSaveEvent_WhenSaveIsCalled() {
        // given
        var eventId = "event-1";
        var event = new EventStatus(eventId, true);

        // when
        repository.save(event);

        // then
        var liveEventIds = repository.findLiveEventIds();
        assertThat(liveEventIds).containsExactly(eventId);
    }

    @Test
    void shouldReturnLiveEventIds_WhenFindLiveEventIdsIsCalled() {
        // given
        repository.save(new EventStatus("event-1", true));
        repository.save(new EventStatus("event-2", false));
        repository.save(new EventStatus("event-3", true));

        // when
        var liveEventIds = repository.findLiveEventIds();

        // then
        assertThat(liveEventIds)
            .hasSize(2)
            .containsExactlyInAnyOrder("event-1", "event-3");
    }

    @Test
    void shouldReturnEmptySet_WhenNoEventsAreLive() {
        // given
        repository.save(new EventStatus("event-1", false));

        // when
        var liveEventIds = repository.findLiveEventIds();

        // then
        assertThat(liveEventIds).isEmpty();
    }

    @Test
    void shouldReturnEmptySet_WhenRepositoryIsEmpty() {
        // when
        var liveEventIds = repository.findLiveEventIds();

        // then
        assertThat(liveEventIds).isEmpty();
    }

    @Test
    void shouldUpdateEvent_WhenSaveIsCalledWithExistingId() {
        // given
        var eventId = "event-1";
        repository.save(new EventStatus(eventId, true));
        repository.save(new EventStatus(eventId, false));

        // when
        var liveEventIds = repository.findLiveEventIds();

        // then
        assertThat(liveEventIds).isEmpty();
    }
}
