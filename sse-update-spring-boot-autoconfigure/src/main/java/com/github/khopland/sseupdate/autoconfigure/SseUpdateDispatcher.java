package com.github.khopland.sseupdate.autoconfigure;

import com.github.khopland.sseupdate.UpdateEventTransport;
import org.springframework.context.SmartLifecycle;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class SseUpdateDispatcher implements SmartLifecycle {
    private final UpdateEventTransport transport;
    private final SseEmitterRegistry registry;
    private final SseUpdateProperties properties;
    private final AtomicBoolean running = new AtomicBoolean();

    private AutoCloseable subscription;
    private ScheduledExecutorService executor;
    private ScheduledFuture<?> heartbeatTask;

    public SseUpdateDispatcher(
            UpdateEventTransport transport,
            SseEmitterRegistry registry,
            SseUpdateProperties properties
    ) {
        this.transport = transport;
        this.registry = registry;
        this.properties = properties;
    }

    @Override
    public void start() {
        if (!running.compareAndSet(false, true)) return;

        subscription = transport.subscribe(registry::broadcast);
        var intervalMillis = Math.max(properties.getHeartbeatInterval().toMillis(), 1);
        executor = Executors.newSingleThreadScheduledExecutor(task -> {
            var thread = new Thread(task, "sse-update-heartbeat");
            thread.setDaemon(true);
            return thread;
        });
        heartbeatTask = executor.scheduleAtFixedRate(
                registry::heartbeat,
                intervalMillis,
                intervalMillis,
                TimeUnit.MILLISECONDS
        );
    }

    @Override
    public void stop() {
        if (!running.compareAndSet(true, false)) return;

        if (heartbeatTask != null) heartbeatTask.cancel(false);
        if (executor != null) executor.shutdownNow();
        if (subscription != null) {
            try {
                subscription.close();
            } catch (Exception ignored) {
                // The runtime is already stopping; emitter cleanup still has to continue.
            }
        }
        heartbeatTask = null;
        executor = null;
        subscription = null;
        registry.completeAll();
    }

    @Override public boolean isRunning() { return running.get(); }
    @Override public boolean isAutoStartup() { return true; }
    @Override public int getPhase() { return Integer.MAX_VALUE; }
}
