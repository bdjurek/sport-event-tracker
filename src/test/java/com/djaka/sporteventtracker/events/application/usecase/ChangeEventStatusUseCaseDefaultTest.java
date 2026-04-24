package com.djaka.sporteventtracker.events.application.usecase;

import com.djaka.sporteventtracker.events.domain.EventStatus;
import com.djaka.sporteventtracker.events.domain.EventStatusRepository;
import com.djaka.sporteventtracker.events.domain.exception.InvalidEventException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ChangeEventStatusUseCaseDefaultTest {

    @Mock
    private EventStatusRepository eventStatusRepository;

    private ChangeEventStatusUseCaseDefault changeEventStatusUseCase;

    @BeforeEach
    void setUp() {
        changeEventStatusUseCase = new ChangeEventStatusUseCaseDefault(eventStatusRepository);
    }

    @Test
    void shouldSaveEvent_WhenEventIsValid() {
        // given
        var event = new EventStatus("event-1", true);

        // when
        changeEventStatusUseCase.changeEventStatus(event);

        // then
        verify(eventStatusRepository).save(event);
    }

    @Test
    void shouldThrowException_WhenEventIsNull() {
        // when & then
        assertThatThrownBy(() -> changeEventStatusUseCase.changeEventStatus(null))
                .isInstanceOf(InvalidEventException.class)
                .hasMessage("Empty event provided.")
                .satisfies(exception -> {
                    var invalidEventException = (InvalidEventException) exception;
                    assertThat(invalidEventException.getErrorCode()).isEqualTo("event_missing");
                });
    }

    @Test
    void shouldThrowException_WhenEventValidationFails() {
        // given
        var eventWithoutId = new EventStatus(null, true);

        // when & then
        assertThatThrownBy(() -> changeEventStatusUseCase.changeEventStatus(eventWithoutId))
                .isInstanceOf(InvalidEventException.class)
                .hasMessage("Invalid event ID.")
                .satisfies(exception -> {
                    var invalidEventException = (InvalidEventException) exception;
                    assertThat(invalidEventException.getErrorCode()).isEqualTo("event_id_missing");
                });
    }
}
