package com.github.khopland.sseupdate;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Domain-neutral notification that tells connected clients which data changed.
 *
 * <p>{@code eventId} identifies this change, not the affected domain object.
 * Consumers can use it to deduplicate retries and as the SSE Last-Event-ID value.</p>
 *
 * @param channel logical data channel, such as {@code tasks}
 * @param action domain-neutral change type, such as {@code updated}
 * @param resourceId optional identifier of the changed resource
 * @param originClientId optional caller-generated client ID to suppress redundant delivery
 * @param data optional application payload
 * @param eventId unique identifier for this update; generated when {@code null}
 * @param occurredAt event creation time; defaults to the current time when {@code null}
 */
public record SseUpdateEvent(
        String channel,
        String action,
        String resourceId,
        String originClientId,
        String data,
        String eventId,
        Instant occurredAt
) {
    public SseUpdateEvent {
        channel = requireText(channel, "channel");
        action = requireText(action, "action");
        eventId = eventId == null ? UUID.randomUUID().toString() : requireText(eventId, "eventId");
        occurredAt = Objects.requireNonNullElseGet(occurredAt, Instant::now);
    }

    public SseUpdateEvent(String channel, String action, String resourceId, String originClientId) {
        this(channel, action, resourceId, originClientId, null, null, null);
    }

    public SseUpdateEvent(String channel, String action) {
        this(channel, action, null, null);
    }

    private static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }
}
