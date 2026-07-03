package com.github.khopland.sseupdate.autoconfigure;

import com.github.khopland.sseupdate.SseUpdatePublisher;
import com.github.khopland.sseupdate.UpdateEventTransport;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@AutoConfiguration(after = LocalTransportAutoConfiguration.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnClass(SseEmitter.class)
@ConditionalOnBean(UpdateEventTransport.class)
@ConditionalOnProperty(prefix = "sse.update", name = "enabled", matchIfMissing = true)
@EnableConfigurationProperties(SseUpdateProperties.class)
public class SseUpdateAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean
    SseUpdatePublisher sseUpdatePublisher(UpdateEventTransport transport) {
        return transport::publish;
    }

    @Bean
    @ConditionalOnMissingBean
    SseSubscriptionResolver sseSubscriptionResolver(SseUpdateProperties properties) {
        return new DefaultSseSubscriptionResolver(properties);
    }

    @Bean
    @ConditionalOnMissingBean
    SseEmitterRegistry sseEmitterRegistry(SseUpdateProperties properties) {
        return new SseEmitterRegistry(properties);
    }

    @Bean
    @ConditionalOnMissingBean
    SseUpdateDispatcher sseUpdateDispatcher(
            UpdateEventTransport transport,
            SseEmitterRegistry registry,
            SseUpdateProperties properties
    ) {
        return new SseUpdateDispatcher(transport, registry, properties);
    }

    @Bean
    @ConditionalOnMissingBean
    SseUpdateController sseUpdateController(
            SseEmitterRegistry registry,
            SseSubscriptionResolver subscriptionResolver
    ) {
        return new SseUpdateController(registry, subscriptionResolver);
    }
}
