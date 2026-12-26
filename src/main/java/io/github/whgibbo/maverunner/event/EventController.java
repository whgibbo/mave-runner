package io.github.whgibbo.maverunner.event;

import java.net.URI;
import java.time.Instant;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/events")
class EventController {

    private final EventPublisher publisher;
    private final EventStore store;

    EventController(EventPublisher publisher, EventStore store) {
        this.publisher = publisher;
        this.store = store;
    }

    record CreateEventRequest(@NotBlank String payload) {
    }

    /** 202 rather than 201: the event is readable only once the consumer has stored it. */
    @PostMapping
    ResponseEntity<Event> create(@Valid @RequestBody CreateEventRequest request) {
        Event event = new Event(UUID.randomUUID(), request.payload(), Instant.now());
        publisher.publish(event);
        return ResponseEntity.accepted().location(URI.create("/events/" + event.id())).body(event);
    }

    @GetMapping("/{id}")
    ResponseEntity<Event> get(@PathVariable UUID id) {
        return ResponseEntity.of(store.findById(id));
    }
}
