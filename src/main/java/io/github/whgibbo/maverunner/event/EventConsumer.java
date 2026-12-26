package io.github.whgibbo.maverunner.event;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
class EventConsumer {

    private final EventStore store;

    EventConsumer(EventStore store) {
        this.store = store;
    }

    /** Saving by id makes redelivery of the same event harmless. */
    @KafkaListener(topics = "${app.events.topic}")
    void onEvent(Event event) {
        store.save(event);
    }
}
