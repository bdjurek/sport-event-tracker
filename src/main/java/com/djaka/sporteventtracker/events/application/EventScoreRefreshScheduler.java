package com.djaka.sporteventtracker.events.application;

import com.djaka.sporteventtracker.events.application.usecase.RefreshLiveEventScoresUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EventScoreRefreshScheduler {

    private final RefreshLiveEventScoresUseCase refreshLiveEventScoresUseCase;

    @Scheduled(fixedDelayString = "${app.event-score.refresh-interval}")
    public void fetchLiveEventScores() {
        refreshLiveEventScoresUseCase.refreshScores();
    }

}
