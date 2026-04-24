package com.djaka.sporteventtracker.events.domain;

import com.djaka.sporteventtracker.events.domain.exception.InvalidEventException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class EventStatusTest {

    @Test
    void shouldNotThrowException_WhenEventIsValid() {
        // given
        var eventStatus = new EventStatus("event-1", true);

        // when & then
        assertThatCode(eventStatus::validate).doesNotThrowAnyException();
    }

    @Test
    void shouldThrowException_WhenIdIsNull() {
        // given
        var eventStatus = new EventStatus(null, true);

        // when & then
        assertThatThrownBy(eventStatus::validate)
            .isInstanceOf(InvalidEventException.class)
            .hasMessage("Invalid event ID.")
            .satisfies(exception -> {
                var invalidEventException = (InvalidEventException) exception;
                assertThat(invalidEventException.getErrorCode()).isEqualTo("event_id_missing");
            });
    }

    @Test
    void shouldThrowException_WhenIdIsBlank() {
        // given
        var eventStatus = new EventStatus("  ", true);

        // when & then
        assertThatThrownBy(eventStatus::validate)
            .isInstanceOf(InvalidEventException.class)
            .hasMessage("Invalid event ID.")
            .satisfies(exception -> {
                var invalidEventException = (InvalidEventException) exception;
                assertThat(invalidEventException.getErrorCode()).isEqualTo("event_id_missing");
            });
    }

    @Test
    void shouldThrowException_WhenIsLiveIsNull() {
        // given
        var eventStatus = new EventStatus("event-1", null);

        // when & then
        assertThatThrownBy(eventStatus::validate)
            .isInstanceOf(InvalidEventException.class)
            .hasMessage("Invalid event state.")
            .satisfies(exception -> {
                var invalidEventException = (InvalidEventException) exception;
                assertThat(invalidEventException.getErrorCode()).isEqualTo("event_state_invalid");
            });
    }
}
