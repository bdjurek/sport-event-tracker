# Sport Event Tracker

A reactive Spring Boot application for tracking sports event scores and publishing them to Kafka.

## Requirements

- **Java 25**
- **Docker & Docker Compose**

## Setup & Run

1. **Run containers (Kafka and Wiremock):**
   ```bash
   docker compose up -d
   ```
   *(Note: Use `docker compose` (V2) as `docker-compose` (V1) is deprecated)*

2. **Run Application:**
   ```bash
   ./gradlew bootRun
   ```

3. **Change Event Status (Example):**
   ```bash
   curl -X POST http://localhost:8080/events/status \
     -H "Content-Type: application/json" \
     -d '{"id": "match-1", "isLive": true}'
   ```

4. **Observe Kafka Events:**
   ```bash
    docker compose exec kafka /opt/kafka/bin/kafka-console-consumer.sh \
        --bootstrap-server localhost:9092 \
        --topic event-score
   ```

## Running Tests

- **Run all tests:**
  ```bash
  ./gradlew test
  ```

## Design Decisions

- **Architecture:** Follows a 3-layer approach (Application, Domain, Infrastructure) to separate concerns and ensure the domain remains infrastructure-agnostic.
- **Reactive Stack:** Utilizes Project Reactor and WebFlux for non-blocking I/O, enabling efficient handling of concurrent score refreshes.
- **Resilience:** Implemented a fixed-delay retry mechanism with backoff for Kafka publication to handle transient network issues.

## AI-Assisted Development

- **Manually Crafted:** Solution architecture, code structure, and feature workflow.
- **AI-Assisted:** Tests, quick project setup (WireMock, Docker Compose), simple autocompletion during feature implementation, and this README manual.
- **Verification:** All AI-assisted parts were thoroughly reviewed, manually verified, and tested by a human.

