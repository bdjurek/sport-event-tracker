package com.djaka.sporteventtracker.events.domain;

import com.djaka.sporteventtracker.events.domain.exception.InvalidEventException;

public record EventStatus(String id, Boolean isLive) {

    public void validate() {
        if (id == null || id.isBlank()) {
            throw InvalidEventException.missingEventId();
        }

        if (isLive == null) {
            throw InvalidEventException.invalidEventState();
        }
    }

}
