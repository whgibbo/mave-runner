package io.github.whgibbo.maverunner.event;

import java.time.Instant;
import java.util.UUID;

public record Event(UUID id, String payload, Instant createdAt) {
}
