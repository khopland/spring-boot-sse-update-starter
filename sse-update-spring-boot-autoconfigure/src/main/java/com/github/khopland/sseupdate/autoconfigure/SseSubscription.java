package com.github.khopland.sseupdate.autoconfigure;

import java.util.Objects;
import java.util.Set;

public record SseSubscription(String clientId, Set<String> channels) {
    public SseSubscription {
        Objects.requireNonNull(clientId, "clientId must not be null");
        channels = channels == null ? Set.of() : Set.copyOf(channels);
    }

    public SseSubscription(String clientId) {
        this(clientId, Set.of());
    }

    public boolean accepts(String channel) {
        return channels.isEmpty() || channels.contains(channel);
    }
}
