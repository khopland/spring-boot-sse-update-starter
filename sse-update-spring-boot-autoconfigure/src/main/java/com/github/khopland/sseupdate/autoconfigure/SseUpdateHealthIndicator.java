package com.github.khopland.sseupdate.autoconfigure;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;

public final class SseUpdateHealthIndicator implements HealthIndicator {
    private final SseEmitterRegistry emitterRegistry;

    public SseUpdateHealthIndicator(SseEmitterRegistry emitterRegistry) {
        this.emitterRegistry = emitterRegistry;
    }

    @Override
    public Health health() {
        return Health.up()
                .withDetail("activeConnections", emitterRegistry.activeConnectionCount())
                .withDetail("sentEvents", emitterRegistry.sentEventCount())
                .withDetail("failedEvents", emitterRegistry.failedEventCount())
                .build();
    }
}
