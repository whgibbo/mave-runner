# mave-runner
maven-runner

Java 17 / Spring Boot 3.5 service using Kafka and Redis, with integration tests on Testcontainers.

`POST /events` → Kafka topic `events` → consumer → Redis → `GET /events/{id}`

## Requirements

JDK 17+ and a running Docker daemon. The Maven Wrapper (`./mvnw`) downloads Maven on first use.

## Commands

| Command | What it does |
| --- | --- |
| `./mvnw verify` | Builds and runs the integration tests (`*IT`) |
| `./mvnw spring-boot:test-run` | Runs the app with throwaway Kafka and Redis containers |
| `./mvnw spring-boot:run` | Runs the app against your own Kafka and Redis |

`spring-boot:run` reads `KAFKA_BOOTSTRAP_SERVERS`, `REDIS_HOST` and `REDIS_PORT` (defaults: `localhost:9092`, `localhost`, `6379`).

```sh
curl -i localhost:8080/events -H 'Content-Type: application/json' -d '{"payload":"hello"}'
```
