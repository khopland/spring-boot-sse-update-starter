package com.github.khopland.sseupdate.local;

import com.github.khopland.sseupdate.SseUpdateEvent;
import com.github.khopland.sseupdate.UpdateEventTransport;

import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/** In-process transport intended for development and single-instance deployments. */
public final class LocalUpdateEventTransport implements UpdateEventTransport {
    private final CopyOnWriteArrayList<Consumer<SseUpdateEvent>> consumers = new CopyOnWriteArrayList<>();

    @Override
    public void publish(SseUpdateEvent event) {
        Objects.requireNonNull(event, "event must not be null");
        consumers.forEach(consumer -> consumer.accept(event));
    }

    @Override
    public AutoCloseable subscribe(Consumer<SseUpdateEvent> consumer) {
        Objects.requireNonNull(consumer, "consumer must not be null");
        consumers.add(consumer);
        return () -> consumers.remove(consumer);
    }
}
