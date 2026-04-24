package com.djaka.sporteventtracker.events.application.usecase;

import com.djaka.sporteventtracker.events.domain.EventStatus;
import com.djaka.sporteventtracker.events.domain.EventStatusRepository;
import com.djaka.sporteventtracker.events.domain.exception.InvalidEventException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ChangeEventStatusUseCaseDefault implements ChangeEventStatusUseCase {

    private final EventStatusRepository eventStatusRepository;

    @Override
    public void changeEventStatus(EventStatus event) {
        if (event == null) {
            throw InvalidEventException.missingEvent();
        }

        event.validate();
        eventStatusRepository.save(event);
        log.info("Event status changed successfully: {}", event);
    }

}
