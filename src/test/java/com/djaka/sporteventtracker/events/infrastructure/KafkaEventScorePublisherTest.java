package com.djaka.sporteventtracker.events.infrastructure;

import com.djaka.sporteventtracker.events.domain.EventScore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KafkaEventScorePublisherTest {

    @Mock
    private KafkaTemplate<String, EventScore> kafkaTemplate;

    private KafkaEventScorePublisher publisher;

    @BeforeEach
    void setUp() {
        publisher = new KafkaEventScorePublisher(kafkaTemplate, 3, Duration.ofSeconds(1));
    }

    @Test
    void shouldPublishSuccessfully_WhenKafkaIsAvailable() {
        // Given
        var eventScore = new EventScore("event-1", "1:0");
        CompletableFuture<SendResult<String, EventScore>> future = CompletableFuture.completedFuture(null);
        when(kafkaTemplate.send(eq(KafkaEventScorePublisher.EVENT_SCORE_TOPIC_NAME), eq("event-1"), eq(eventScore)))
            .thenReturn(future);

        // When
        var result = publisher.publishEventScore(eventScore);

        // Then
        StepVerifier.create(result)
            .verifyComplete();

        verify(kafkaTemplate, times(1)).send(any(), any(), any());
    }

    @Test
    void shouldRetryAndSucceed_WhenKafkaIsTemporarilyUnavailable() {
        // Given
        var eventScore = new EventScore("event-1", "1:0");
        var failedFuture = new CompletableFuture<SendResult<String, EventScore>>();
        failedFuture.completeExceptionally(new RuntimeException("Kafka down"));
        
        CompletableFuture<SendResult<String, EventScore>> successFuture = CompletableFuture.completedFuture(null);

        when(kafkaTemplate.send(eq(KafkaEventScorePublisher.EVENT_SCORE_TOPIC_NAME), eq("event-1"), eq(eventScore)))
            .thenReturn(failedFuture)
            .thenReturn(successFuture);

        // When
        var result = publisher.publishEventScore(eventScore);

        // Then
        StepVerifier.withVirtualTime(() -> result)
            .expectSubscription()
            .thenAwait(Duration.ofSeconds(1)) // Wait for first retry
            .verifyComplete();

        verify(kafkaTemplate, times(2)).send(any(), any(), any());
    }

    @Test
    void shouldIgnore_WhenKafkaFixedTimeoutIsReached() {
        // Given
        var eventScore = new EventScore("event-1", "1:0");
        var failedFuture = new CompletableFuture<SendResult<String, EventScore>>();
        failedFuture.completeExceptionally(new RuntimeException("Kafka down"));

        // Always fail
        when(kafkaTemplate.send(eq(KafkaEventScorePublisher.EVENT_SCORE_TOPIC_NAME), eq("event-1"), eq(eventScore)))
            .thenReturn(failedFuture);

        // When
        var result = publisher.publishEventScore(eventScore);

        // Then
        StepVerifier.withVirtualTime(() -> result)
            .expectSubscription()
            .thenAwait(Duration.ofSeconds(3)) // Wait for all 3 retries (1s each)
            .verifyComplete(); // Should complete (ignore error) after retries

        // 1 original attempt + 3 retries = 4 total attempts
        verify(kafkaTemplate, times(4)).send(any(), any(), any());
    }
}
