package com.djaka.sporteventtracker.events.application.usecase;

import com.djaka.sporteventtracker.events.domain.EventScore;
import com.djaka.sporteventtracker.events.domain.EventScoreDataProvider;
import com.djaka.sporteventtracker.events.domain.EventScorePublisher;
import com.djaka.sporteventtracker.events.domain.EventStatusRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RefreshLiveEventScoresUseCaseDefaultTest {

    @Mock
    private EventStatusRepository eventStatusRepository;

    @Mock
    private EventScoreDataProvider eventScoreDataProvider;

    @Mock
    private EventScorePublisher eventScorePublisher;

    private RefreshLiveEventScoresUseCaseDefault useCase;

    @BeforeEach
    void setUp() {
        useCase = new RefreshLiveEventScoresUseCaseDefault(
                eventStatusRepository,
                eventScoreDataProvider,
                eventScorePublisher
        );
    }

    @Test
    void shouldRefreshScores_WhenLiveEventsExist() {
        // given
        var eventId = "event-1";
        var eventScore = new EventScore(eventId, "1-0");
        when(eventStatusRepository.findLiveEventIds()).thenReturn(Set.of(eventId));
        when(eventScoreDataProvider.fetchCurrentScore(eventId)).thenReturn(Mono.just(eventScore));
        when(eventScorePublisher.publishEventScore(eventScore)).thenReturn(Mono.empty());

        // when
        useCase.refreshScores();

        // then
        verify(eventScoreDataProvider).fetchCurrentScore(eventId);
        verify(eventScorePublisher).publishEventScore(eventScore);
    }

    @Test
    void shouldDoNothing_WhenNoLiveEventsFound() {
        // given
        when(eventStatusRepository.findLiveEventIds()).thenReturn(Collections.emptySet());

        // when
        useCase.refreshScores();

        // then
        verify(eventScoreDataProvider, never()).fetchCurrentScore(any());
        verify(eventScorePublisher, never()).publishEventScore(any());
    }

    @Test
    void shouldDoNothing_WhenLiveEventIdsListIsNull() {
        // given
        when(eventStatusRepository.findLiveEventIds()).thenReturn(null);

        // when
        useCase.refreshScores();

        // then
        verify(eventScoreDataProvider, never()).fetchCurrentScore(any());
        verify(eventScorePublisher, never()).publishEventScore(any());
    }

    @Test
    void shouldSkipEvent_WhenEventIdIsBlank() {
        // given
        when(eventStatusRepository.findLiveEventIds()).thenReturn(Set.of(" ", ""));

        // when
        useCase.refreshScores();

        // then
        verify(eventScoreDataProvider, never()).fetchCurrentScore(any());
    }

    @Test
    void shouldContinueRefreshing_WhenFetchingScoreFailsForOneEvent() {
        // given
        var eventId1 = "event-1";
        var eventId2 = "event-2";
        var eventScore2 = new EventScore(eventId2, "2:2");

        when(eventStatusRepository.findLiveEventIds()).thenReturn(Set.of(eventId1, eventId2));
        when(eventScoreDataProvider.fetchCurrentScore(eventId1)).thenReturn(Mono.error(new RuntimeException("Unexpected error")));
        when(eventScoreDataProvider.fetchCurrentScore(eventId2)).thenReturn(Mono.just(eventScore2));
        when(eventScorePublisher.publishEventScore(eventScore2)).thenReturn(Mono.empty());

        // when
        useCase.refreshScores();

        // then
        verify(eventScoreDataProvider).fetchCurrentScore(eventId1);
        verify(eventScoreDataProvider).fetchCurrentScore(eventId2);
        verify(eventScorePublisher).publishEventScore(eventScore2);
    }

    @Test
    void shouldContinueRefreshing_WhenPublishingScoreFailsForOneEvent() {
        // given
        var eventId1 = "event-1";
        var eventId2 = "event-2";
        var eventScore1 = new EventScore(eventId1, "1:1");
        var eventScore2 = new EventScore(eventId2, "2:2");

        when(eventStatusRepository.findLiveEventIds()).thenReturn(Set.of(eventId1, eventId2));
        when(eventScoreDataProvider.fetchCurrentScore(eventId1)).thenReturn(Mono.just(eventScore1));
        when(eventScoreDataProvider.fetchCurrentScore(eventId2)).thenReturn(Mono.just(eventScore2));
        when(eventScorePublisher.publishEventScore(eventScore1)).thenReturn(Mono.error(new RuntimeException("Unexpected error")));
        when(eventScorePublisher.publishEventScore(eventScore2)).thenReturn(Mono.empty());

        // when
        useCase.refreshScores();

        // then
        verify(eventScoreDataProvider).fetchCurrentScore(eventId1);
        verify(eventScoreDataProvider).fetchCurrentScore(eventId2);
        verify(eventScorePublisher).publishEventScore(eventScore1);
        verify(eventScorePublisher).publishEventScore(eventScore2);
    }

    @Test
    void shouldHandleEmptyScore_WhenDataProviderReturnsEmpty() {
        // given
        var eventId = "event-1";
        when(eventStatusRepository.findLiveEventIds()).thenReturn(Set.of(eventId));
        when(eventScoreDataProvider.fetchCurrentScore(eventId)).thenReturn(Mono.empty());

        // when
        useCase.refreshScores();

        // then
        verify(eventScoreDataProvider).fetchCurrentScore(eventId);
        verify(eventScorePublisher, never()).publishEventScore(any());
    }
}
