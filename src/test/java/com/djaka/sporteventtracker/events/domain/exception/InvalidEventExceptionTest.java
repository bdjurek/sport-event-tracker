package com.djaka.sporteventtracker.events.domain.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InvalidEventExceptionTest {

    @Test
    void shouldHaveCorrectErrorCodeAndMessage_WhenMissingEventIsCalled() {
        // when
        var exception = InvalidEventException.missingEvent();

        // then
        assertThat(exception.getErrorCode()).isEqualTo("event_missing");
        assertThat(exception.getMessage()).isEqualTo("Empty event provided.");
    }

    @Test
    void shouldHaveCorrectErrorCodeAndMessage_WhenMissingEventIdIsCalled() {
        // when
        var exception = InvalidEventException.missingEventId();

        // then
        assertThat(exception.getErrorCode()).isEqualTo("event_id_missing");
        assertThat(exception.getMessage()).isEqualTo("Invalid event ID.");
    }

    @Test
    void shouldHaveCorrectErrorCodeAndMessage_WhenInvalidEventStateIsCalled() {
        // when
        var exception = InvalidEventException.invalidEventState();

        // then
        assertThat(exception.getErrorCode()).isEqualTo("event_state_invalid");
        assertThat(exception.getMessage()).isEqualTo("Invalid event state.");
    }

    @Test
    void shouldHaveCorrectErrorCodeAndMessage_WhenScoreNotAvailableIsCalled() {
        // given
        var eventId = "test-event-123";

        // when
        var exception = InvalidEventException.scoreNotAvailable(eventId);

        // then
        assertThat(exception.getErrorCode()).isEqualTo("score_not_available");
        assertThat(exception.getMessage()).isEqualTo("Score for event ID test-event-123 not available.");
    }
}
