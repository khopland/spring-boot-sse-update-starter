package com.github.khopland.sseupdate.autoconfigure;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.context.annotation.Bean;

@AutoConfiguration(after = SseUpdateAutoConfiguration.class)
@ConditionalOnClass(HealthIndicator.class)
@ConditionalOnBean(SseEmitterRegistry.class)
@ConditionalOnProperty(prefix = "sse.update", name = "health-enabled", matchIfMissing = true)
public class SseUpdateHealthAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean(name = "sseUpdateHealthIndicator")
    SseUpdateHealthIndicator sseUpdateHealthIndicator(SseEmitterRegistry emitterRegistry) {
        return new SseUpdateHealthIndicator(emitterRegistry);
    }
}
