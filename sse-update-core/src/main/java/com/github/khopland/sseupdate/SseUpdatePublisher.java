package com.github.khopland.sseupdate;

/** Application-facing API for announcing a committed change. */
@FunctionalInterface
public interface SseUpdatePublisher {
    /** Publishes an update through the configured transport. */
    void publish(SseUpdateEvent event);
}
