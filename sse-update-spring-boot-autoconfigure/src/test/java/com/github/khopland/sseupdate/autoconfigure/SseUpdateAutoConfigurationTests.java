package com.github.khopland.sseupdate.autoconfigure;

import com.github.khopland.sseupdate.SseUpdateEvent;
import com.github.khopland.sseupdate.SseUpdatePublisher;
import com.github.khopland.sseupdate.UpdateEventTransport;
import com.github.khopland.sseupdate.local.LocalUpdateEventTransport;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;

import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;

class SseUpdateAutoConfigurationTests {
    private final WebApplicationContextRunner contextRunner = new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    LocalTransportAutoConfiguration.class,
                    SseUpdateAutoConfiguration.class,
                    SseUpdateMetricsAutoConfiguration.class,
                    SseUpdateHealthAutoConfiguration.class
            ));

    @Test
    void configuresLocalTransportAndSseRuntimeByDefault() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(UpdateEventTransport.class);
            assertThat(context).hasSingleBean(LocalUpdateEventTransport.class);
            assertThat(context).hasSingleBean(SseUpdatePublisher.class);
            assertThat(context).hasSingleBean(SseEmitterRegistry.class);
            assertThat(context).hasSingleBean(SseUpdateController.class);
            assertThat(context).hasSingleBean(SseUpdateMetrics.class);
            assertThat(context).hasSingleBean(SseUpdateHealthIndicator.class);
        });
    }

    @Test
    void backsOffWhenTheUserSuppliesATransport() {
        contextRunner
                .withBean(UpdateEventTransport.class, NoOpTransport::new)
                .run(context -> {
                    assertThat(context).hasSingleBean(UpdateEventTransport.class);
                    assertThat(context).doesNotHaveBean(LocalUpdateEventTransport.class);
                    assertThat(context.getBean(UpdateEventTransport.class)).isInstanceOf(NoOpTransport.class);
                });
    }

    @Test
    void canBeDisabledWithConfiguration() {
        contextRunner
                .withPropertyValues("sse.update.enabled=false")
                .run(context -> {
                    assertThat(context).hasSingleBean(UpdateEventTransport.class);
                    assertThat(context).doesNotHaveBean(SseUpdatePublisher.class);
                    assertThat(context).doesNotHaveBean(SseUpdateController.class);
                });
    }

    private static final class NoOpTransport implements UpdateEventTransport {
        @Override public void publish(SseUpdateEvent event) {}
        @Override public AutoCloseable subscribe(Consumer<SseUpdateEvent> consumer) { return () -> {}; }
    }
}
