package com.djaka.sporteventtracker.events.infrastructure;

import com.djaka.sporteventtracker.events.domain.EventScore;
import com.djaka.sporteventtracker.events.domain.EventScorePublisher;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.time.Duration;

@Component
@Slf4j
public class KafkaEventScorePublisher implements EventScorePublisher {

    public static final String EVENT_SCORE_TOPIC_NAME = "event-score";

    private final KafkaTemplate<String, EventScore> kafkaTemplate;
    private final int maxAttempts;
    private final Duration retryBackoff;

    public KafkaEventScorePublisher(KafkaTemplate<String, EventScore> kafkaTemplate,
                                   @Value("${app.event-score.publisher.retry.max-attempts}") int maxAttempts,
                                   @Value("${app.event-score.publisher.retry.backoff}") Duration retryBackoff) {
        this.kafkaTemplate = kafkaTemplate;
        this.maxAttempts = maxAttempts;
        this.retryBackoff = retryBackoff;
    }

    @Override
    public Mono<Void> publishEventScore(EventScore eventScore) {
        return Mono.fromFuture(() -> kafkaTemplate.send(EVENT_SCORE_TOPIC_NAME, eventScore.id(), eventScore))
            .retryWhen(Retry.fixedDelay(maxAttempts, retryBackoff)
                .doBeforeRetry(retrySignal -> log.warn("Retrying Kafka publication for event {}. Attempt: {}",
                    eventScore.id(), retrySignal.totalRetries() + 1))
            )
            .onErrorResume(exception -> {
                log.error("Failed to publish event score to Kafka for event {} after retries: {}",
                    eventScore.id(), exception.getMessage());
                return Mono.empty();
            })
            .then();
    }

}
