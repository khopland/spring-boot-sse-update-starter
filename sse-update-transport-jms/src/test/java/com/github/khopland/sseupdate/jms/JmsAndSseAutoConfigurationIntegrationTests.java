package com.github.khopland.sseupdate.jms;

import com.github.khopland.sseupdate.SseUpdatePublisher;
import com.github.khopland.sseupdate.UpdateEventTransport;
import com.github.khopland.sseupdate.autoconfigure.LocalTransportAutoConfiguration;
import com.github.khopland.sseupdate.autoconfigure.SseUpdateAutoConfiguration;
import com.github.khopland.sseupdate.autoconfigure.SseUpdateController;
import com.github.khopland.sseupdate.local.LocalUpdateEventTransport;
import jakarta.jms.ConnectionFactory;
import org.apache.activemq.artemis.core.config.impl.ConfigurationImpl;
import org.apache.activemq.artemis.core.server.embedded.EmbeddedActiveMQ;
import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class JmsAndSseAutoConfigurationIntegrationTests {
    @Test
    void jmsTransportIsAvailableBeforeTheSseRuntimeIsConfigured() throws Exception {
        var configuration = new ConfigurationImpl()
                .setPersistenceEnabled(false)
                .setSecurityEnabled(false)
                .addAcceptorConfiguration("in-vm-auto-config", "vm://1");
        var broker = new EmbeddedActiveMQ().setConfiguration(configuration);
        broker.start();

        try (var connectionFactory = new ActiveMQConnectionFactory("vm://1")) {
            new WebApplicationContextRunner()
                    .withConfiguration(AutoConfigurations.of(
                            JmsTransportAutoConfiguration.class,
                            LocalTransportAutoConfiguration.class,
                            SseUpdateAutoConfiguration.class
                    ))
                    .withBean(ConnectionFactory.class, () -> connectionFactory)
                    .withPropertyValues(
                            "sse.update.transport=jms",
                            "sse.update.heartbeat-interval=1h"
                    )
                    .run(context -> {
                        assertThat(context).hasSingleBean(UpdateEventTransport.class);
                        assertThat(context).hasSingleBean(JmsUpdateEventTransport.class);
                        assertThat(context).doesNotHaveBean(LocalUpdateEventTransport.class);
                        assertThat(context).hasSingleBean(SseUpdatePublisher.class);
                        assertThat(context).hasSingleBean(SseUpdateController.class);
                    });
        } finally {
            broker.stop();
        }
    }
}
