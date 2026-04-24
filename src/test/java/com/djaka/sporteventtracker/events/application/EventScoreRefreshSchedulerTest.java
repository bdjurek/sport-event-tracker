package com.djaka.sporteventtracker.events.application;

import com.djaka.sporteventtracker.events.application.usecase.RefreshLiveEventScoresUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EventScoreRefreshSchedulerTest {

    @Mock
    private RefreshLiveEventScoresUseCase refreshLiveEventScoresUseCase;

    private EventScoreRefreshScheduler eventScoreRefreshScheduler;

    @BeforeEach
    void setUp() {
        eventScoreRefreshScheduler = new EventScoreRefreshScheduler(refreshLiveEventScoresUseCase);
    }

    @Test
    void shouldCallRefreshScores_WhenFetchLiveEventScoresIsCalled() {
        // when
        eventScoreRefreshScheduler.fetchLiveEventScores();

        // then
        verify(refreshLiveEventScoresUseCase).refreshScores();
    }
}
