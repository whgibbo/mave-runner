package io.github.whgibbo.maverunner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;

import io.github.whgibbo.maverunner.event.Event;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
class EventFlowIT {

    @Autowired
    private TestRestTemplate rest;

    @Autowired
    private StringRedisTemplate redis;

    @Test
    void postedEventTravelsThroughKafkaIntoRedis() {
        ResponseEntity<Event> posted = rest.postForEntity("/events", Map.of("payload", "hello"), Event.class);

        assertThat(posted.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
        Event event = posted.getBody();
        assertThat(event).isNotNull();
        assertThat(event.payload()).isEqualTo("hello");

        await().atMost(Duration.ofSeconds(30))
                .untilAsserted(() -> assertThat(redis.hasKey("event:" + event.id())).isTrue());

        ResponseEntity<Event> fetched = rest.getForEntity(posted.getHeaders().getLocation(), Event.class);
        assertThat(fetched.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(fetched.getBody()).isEqualTo(event);
    }

    @Test
    void unknownEventReturns404() {
        assertThat(rest.getForEntity("/events/{id}", Event.class, UUID.randomUUID()).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void blankPayloadIsRejected() {
        assertThat(rest.postForEntity("/events", Map.of("payload", " "), String.class).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
