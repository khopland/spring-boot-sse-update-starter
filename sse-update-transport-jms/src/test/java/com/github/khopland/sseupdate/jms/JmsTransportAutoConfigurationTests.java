package com.github.khopland.sseupdate.jms;

import com.github.khopland.sseupdate.UpdateEventTransport;
import jakarta.jms.ConnectionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class JmsTransportAutoConfigurationTests {
    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(JmsTransportAutoConfiguration.class))
            .withBean(ConnectionFactory.class, () -> mock(ConnectionFactory.class));

    @Test
    void configuresJmsTransportWhenSelected() {
        contextRunner
                .withPropertyValues(
                        "sse.update.transport=jms",
                        "sse.update.jms.destination=application-updates"
                )
                .run(context -> {
                    assertThat(context).hasSingleBean(UpdateEventTransport.class);
                    assertThat(context).hasSingleBean(JmsUpdateEventTransport.class);
                });
    }

    @Test
    void doesNotConfigureJmsTransportByDefault() {
        contextRunner.run(context -> assertThat(context).doesNotHaveBean(UpdateEventTransport.class));
    }
}
