package com.djaka.sporteventtracker.events.application.usecase;

import com.djaka.sporteventtracker.events.domain.EventScoreDataProvider;
import com.djaka.sporteventtracker.events.domain.EventScorePublisher;
import com.djaka.sporteventtracker.events.domain.EventStatusRepository;
import com.djaka.sporteventtracker.events.domain.exception.InvalidEventException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@Slf4j
public class RefreshLiveEventScoresUseCaseDefault implements RefreshLiveEventScoresUseCase {

    private final EventStatusRepository eventStatusRepository;
    private final EventScoreDataProvider eventScoreDataProvider;
    private final EventScorePublisher eventScorePublisher;

    @Override
    public void refreshScores() {
        var liveEventIds = eventStatusRepository.findLiveEventIds();
        if (liveEventIds == null || liveEventIds.isEmpty()) {
            log.info("Skipping event score refresh as no live events found.");
            return;
        }

        log.info("Refreshing event scores for {} live event(s).", liveEventIds.size());
        Flux.fromIterable(liveEventIds)
            .filter(eventId -> !eventId.isBlank())
            .flatMap(eventId -> eventScoreDataProvider.fetchCurrentScore(eventId)
                .switchIfEmpty(Mono.error(InvalidEventException.scoreNotAvailable(eventId)))
                .flatMap(eventScorePublisher::publishEventScore)
                .onErrorResume(exception -> {
                    log.error("Error refreshing score for event {}: {}", eventId, exception.getMessage());
                    return Mono.empty();
                })
            )
            .subscribe();
    }

}
