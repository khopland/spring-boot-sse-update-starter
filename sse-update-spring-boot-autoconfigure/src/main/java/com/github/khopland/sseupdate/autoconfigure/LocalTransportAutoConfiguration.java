package com.github.khopland.sseupdate.autoconfigure;

import com.github.khopland.sseupdate.UpdateEventTransport;
import com.github.khopland.sseupdate.local.LocalUpdateEventTransport;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@ConditionalOnClass(LocalUpdateEventTransport.class)
@ConditionalOnProperty(prefix = "sse.update", name = "transport", havingValue = "local", matchIfMissing = true)
public class LocalTransportAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean(UpdateEventTransport.class)
    LocalUpdateEventTransport localUpdateEventTransport() {
        return new LocalUpdateEventTransport();
    }
}
