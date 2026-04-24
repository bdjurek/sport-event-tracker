package com.djaka.sporteventtracker.events.application.usecase;

import com.djaka.sporteventtracker.events.domain.EventStatus;

public interface ChangeEventStatusUseCase {
    
    void changeEventStatus(EventStatus event);
    
}
