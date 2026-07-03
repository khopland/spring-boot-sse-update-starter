package com.github.khopland.sseupdate.autoconfigure;

import io.micrometer.core.instrument.binder.MeterBinder;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

@AutoConfiguration(after = SseUpdateAutoConfiguration.class)
@ConditionalOnClass(MeterBinder.class)
@ConditionalOnBean(SseEmitterRegistry.class)
@ConditionalOnProperty(prefix = "sse.update", name = "metrics-enabled", matchIfMissing = true)
public class SseUpdateMetricsAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean
    SseUpdateMetrics sseUpdateMetrics(SseEmitterRegistry emitterRegistry) {
        return new SseUpdateMetrics(emitterRegistry);
    }
}
