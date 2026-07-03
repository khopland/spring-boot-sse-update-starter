package com.github.khopland.sseupdate.autoconfigure;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.FunctionCounter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.binder.MeterBinder;

public final class SseUpdateMetrics implements MeterBinder {
    private final SseEmitterRegistry emitterRegistry;

    public SseUpdateMetrics(SseEmitterRegistry emitterRegistry) {
        this.emitterRegistry = emitterRegistry;
    }

    @Override
    public void bindTo(MeterRegistry registry) {
        Gauge.builder("sse.update.connections.active", emitterRegistry, SseEmitterRegistry::activeConnectionCount)
                .description("Current number of active SSE connections")
                .register(registry);
        FunctionCounter.builder("sse.update.events.sent", emitterRegistry, SseEmitterRegistry::sentEventCount)
                .description("Number of events sent to SSE connections")
                .register(registry);
        FunctionCounter.builder("sse.update.events.failed", emitterRegistry, SseEmitterRegistry::failedEventCount)
                .description("Number of failed SSE event sends")
                .register(registry);
    }
}
