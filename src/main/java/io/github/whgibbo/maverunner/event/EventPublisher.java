package io.github.whgibbo.maverunner.event;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
class EventPublisher {

    private final KafkaTemplate<String, Event> kafkaTemplate;
    private final String topic;

    EventPublisher(KafkaTemplate<String, Event> kafkaTemplate, @Value("${app.events.topic}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    /** Blocks until Kafka acknowledges the record, so a failed send reaches the caller. */
    void publish(Event event) {
        kafkaTemplate.send(topic, event.id().toString(), event).join();
    }
}
