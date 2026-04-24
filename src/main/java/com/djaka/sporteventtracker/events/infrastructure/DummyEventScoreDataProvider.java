package com.djaka.sporteventtracker.events.infrastructure;

import com.djaka.sporteventtracker.events.domain.EventScore;
import com.djaka.sporteventtracker.events.domain.EventScoreDataProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Component
@Slf4j
public class DummyEventScoreDataProvider implements EventScoreDataProvider {

    private final WebClient webClient;

    private final Duration responseTimeout;

    public DummyEventScoreDataProvider(WebClient.Builder webClientBuilder,
                                       @Value("${app.event-score.data-provider.base-url}") String dataProviderBaseUrl,
                                       @Value("${app.event-score.data-provider.response-timeout}") Duration responseTimeout) {
        this.responseTimeout = responseTimeout;
        this.webClient = webClientBuilder
            .baseUrl(dataProviderBaseUrl)
            .build();
    }

    @Override
    public Mono<EventScore> fetchCurrentScore(String eventId) {
        return webClient.get()
            .uri("/event-scores/{eventId}", eventId)
            .retrieve()
            .bodyToMono(EventScoreResponse.class)
            .timeout(responseTimeout)
            .map(response -> new EventScore(response.eventId(), response.currentScore()))
            .onErrorResume(WebClientResponseException.NotFound.class, exception -> {
                log.debug("Score not found for event {}: {}", eventId, exception.getMessage());
                return Mono.empty();
            });
    }

    private record EventScoreResponse(String eventId, String currentScore) {}
}
