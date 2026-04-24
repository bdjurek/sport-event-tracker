package com.djaka.sporteventtracker.events.infrastructure;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.test.StepVerifier;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.assertj.core.api.Assertions.assertThat;

class DummyEventScoreDataProviderTest {

    private MockWebServer mockWebServer;
    private DummyEventScoreDataProvider dataProvider;

    @BeforeEach
    void setUp() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();

        var webClientBuilder = WebClient.builder();
        var baseUrl = mockWebServer.url("/").toString();
        var responseTimeout = Duration.ofSeconds(2);

        dataProvider = new DummyEventScoreDataProvider(webClientBuilder, baseUrl, responseTimeout);
    }

    @AfterEach
    void tearDown() throws IOException {
        mockWebServer.shutdown();
    }

    @Test
    void shouldReturnEventScore_WhenApiReturnsSuccess() {
        // given
        var eventId = "event-123";
        var expectedScore = "2:1";
        mockWebServer.enqueue(new MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody("{\"eventId\": \"" + eventId + "\", \"currentScore\": \"" + expectedScore + "\"}"));

        // when
        var result = dataProvider.fetchCurrentScore(eventId);

        // then
        StepVerifier.create(result)
            .assertNext(eventScore -> {
                assertThat(eventScore.id()).isEqualTo(eventId);
                assertThat(eventScore.score()).isEqualTo(expectedScore);
            })
            .verifyComplete();
    }

    @Test
    void shouldReturnEmpty_WhenApiReturnsNotFound() {
        // given
        var eventId = "non-existent";
        mockWebServer.enqueue(new MockResponse().setResponseCode(404));

        // when
        var result = dataProvider.fetchCurrentScore(eventId);

        // then
        StepVerifier.create(result)
            .verifyComplete();
    }

    @Test
    void shouldError_WhenApiReturnsInternalServerError() {
        // given
        var eventId = "event-123";
        mockWebServer.enqueue(new MockResponse().setResponseCode(500));

        // when
        var result = dataProvider.fetchCurrentScore(eventId);

        // then
        StepVerifier.create(result)
            .expectError()
            .verify();
    }

    @Test
    void shouldError_WhenApiTimesOut() {
        // given
        var eventId = "event-123";
        mockWebServer.enqueue(new MockResponse()
            .setBodyDelay(3, TimeUnit.SECONDS)
            .setBody("{\"eventId\": \"event-123\", \"currentScore\": \"1:0\"}"));

        // when
        var result = dataProvider.fetchCurrentScore(eventId);

        // then
        StepVerifier.create(result)
            .expectError(TimeoutException.class)
            .verify();
    }
}
