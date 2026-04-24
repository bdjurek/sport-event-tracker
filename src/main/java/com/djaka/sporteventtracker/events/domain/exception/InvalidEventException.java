package com.djaka.sporteventtracker.events.domain.exception;

import com.djaka.sporteventtracker.common.DomainException;

public class InvalidEventException extends DomainException {

    private InvalidEventException(String errorCode, String message) {
        super(errorCode, message);
    }

    public static InvalidEventException missingEvent() {
        return new InvalidEventException("event_missing", "Empty event provided.");
    }

    public static InvalidEventException missingEventId() {
        return new InvalidEventException("event_id_missing", "Invalid event ID.");
    }

    public static InvalidEventException invalidEventState() {
        return new InvalidEventException("event_state_invalid", "Invalid event state.");
    }

    public static InvalidEventException scoreNotAvailable(String eventId) {
        return new InvalidEventException("score_not_available", "Score for event ID %s not available.".formatted(eventId));
    }

}
