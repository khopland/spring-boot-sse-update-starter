package com.github.khopland.sseupdate.jms;

import com.github.khopland.sseupdate.SseUpdateEvent;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class JmsUpdateEventCodecTests {
    @Test
    void roundTripsTheStableEventEnvelope() {
        var event = new SseUpdateEvent(
                "tasks",
                "updated",
                "42",
                "browser-1",
                "summary",
                "event-1",
                Instant.parse("2026-07-03T20:00:00Z")
        );
        var codec = new JmsUpdateEventCodec();

        var decoded = codec.decode(codec.encode(event));

        assertThat(decoded).isEqualTo(event);
    }
}
