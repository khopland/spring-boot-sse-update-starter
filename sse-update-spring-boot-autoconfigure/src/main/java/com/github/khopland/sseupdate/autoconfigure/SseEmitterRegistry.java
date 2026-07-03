package com.github.khopland.sseupdate.autoconfigure;

import com.github.khopland.sseupdate.SseUpdateEvent;
import org.springframework.http.MediaType;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import static org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE;

public class SseEmitterRegistry {
    private record Connection(SseSubscription subscription, SseEmitter emitter) {}

    private final SseUpdateProperties properties;
    private final ConcurrentHashMap<String, Connection> connections = new ConcurrentHashMap<>();
    private final AtomicLong sentEvents = new AtomicLong();
    private final AtomicLong failedEvents = new AtomicLong();

    public SseEmitterRegistry(SseUpdateProperties properties) {
        this.properties = properties;
    }

    public SseEmitter open(SseSubscription subscription) {
        if (connections.size() >= properties.getMaxConnections()) {
            throw new ResponseStatusException(SERVICE_UNAVAILABLE, "Maximum SSE connection count reached");
        }

        var connectionId = UUID.randomUUID().toString();
        var emitter = new SseEmitter(properties.getConnectionTimeout().toMillis());
        connections.put(connectionId, new Connection(subscription, emitter));

        emitter.onCompletion(() -> connections.remove(connectionId));
        emitter.onTimeout(() -> {
            connections.remove(connectionId);
            emitter.complete();
        });
        emitter.onError(error -> connections.remove(connectionId));
        return emitter;
    }

    public void broadcast(SseUpdateEvent event) {
        connections.forEach((connectionId, connection) -> {
            if (connection.subscription().clientId().equals(event.originClientId())
                    || !connection.subscription().accepts(event.channel())) {
                return;
            }

            try {
                connection.emitter().send(SseEmitter.event()
                        .id(event.eventId())
                        .name(event.channel())
                        .data(event, MediaType.APPLICATION_JSON));
                sentEvents.incrementAndGet();
            } catch (Exception ignored) {
                connections.remove(connectionId);
                failedEvents.incrementAndGet();
                connection.emitter().complete();
            }
        });
    }

    public void heartbeat() {
        connections.forEach((connectionId, connection) -> {
            try {
                connection.emitter().send(SseEmitter.event().name("heartbeat").data("ping"));
            } catch (Exception ignored) {
                connections.remove(connectionId);
                connection.emitter().complete();
            }
        });
    }

    public void completeAll() {
        connections.values().forEach(connection -> connection.emitter().complete());
        connections.clear();
    }

    public int activeConnectionCount() { return connections.size(); }
    public long sentEventCount() { return sentEvents.get(); }
    public long failedEventCount() { return failedEvents.get(); }
}
