package com.djaka.sporteventtracker.events.application;

import com.djaka.sporteventtracker.TestcontainersConfiguration;
import com.djaka.sporteventtracker.events.domain.EventStatus;
import com.djaka.sporteventtracker.events.domain.EventStatusRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.assertj.core.api.Assertions.assertThat;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class EventRestControllerFunctionalTest {

    private WebTestClient webTestClient;

    @LocalServerPort
    private int port;

    @Autowired
    private EventStatusRepository eventStatusRepository;

    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        webTestClient = WebTestClient.bindToServer()
            .baseUrl("http://localhost:" + port)
            .build();
    }

    @Test
    void shouldReturnOkAndSaveEvent_WhenEventStatusIsChanged() {
        // given
        var eventId = "event-123";
        var eventStatus = new EventStatus(eventId, true);

        // when
        webTestClient.post()
            .uri("/events/status")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(eventStatus)
            .exchange()
            // then
            .expectStatus().isOk()
            .expectBody(EventStatus.class)
            .value(response -> {
                assertThat(response.id()).isEqualTo(eventId);
                assertThat(response.isLive()).isTrue();
            });

        assertThat(eventStatusRepository.findLiveEventIds()).contains(eventId);
    }
}
