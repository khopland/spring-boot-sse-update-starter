package com.github.khopland.sseupdate.jms;

import com.github.khopland.sseupdate.UpdateEventTransport;
import jakarta.jms.ConnectionFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.jms.core.JmsTemplate;

@AutoConfiguration(beforeName = "com.github.khopland.sseupdate.autoconfigure.SseUpdateAutoConfiguration")
@ConditionalOnClass({ConnectionFactory.class, JmsTemplate.class})
@ConditionalOnBean(ConnectionFactory.class)
@ConditionalOnMissingBean(UpdateEventTransport.class)
@ConditionalOnProperty(prefix = "sse.update", name = "transport", havingValue = "jms")
@EnableConfigurationProperties(SseUpdateJmsProperties.class)
public class JmsTransportAutoConfiguration {
    @Bean
    JmsUpdateEventTransport jmsUpdateEventTransport(
            ConnectionFactory connectionFactory,
            SseUpdateJmsProperties properties
    ) {
        return new JmsUpdateEventTransport(connectionFactory, properties.getDestination());
    }
}
