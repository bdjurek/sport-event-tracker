package com.djaka.sporteventtracker.events.application;

import com.djaka.sporteventtracker.events.application.usecase.ChangeEventStatusUseCase;
import com.djaka.sporteventtracker.events.domain.EventStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class EventRestController {

    private final ChangeEventStatusUseCase changeEventStatusUseCase;

    @PostMapping("/events/status")
    public ResponseEntity<EventStatus> changeEventStatus(@RequestBody EventStatus event) {
        changeEventStatusUseCase.changeEventStatus(event);
        return ResponseEntity.status(HttpStatus.OK)
            .body(event);
    }

}
