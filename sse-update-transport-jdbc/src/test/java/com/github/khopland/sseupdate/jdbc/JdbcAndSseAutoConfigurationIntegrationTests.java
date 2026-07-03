package com.github.khopland.sseupdate.jdbc;

import com.github.khopland.sseupdate.SseUpdatePublisher;
import com.github.khopland.sseupdate.UpdateEventTransport;
import com.github.khopland.sseupdate.autoconfigure.LocalTransportAutoConfiguration;
import com.github.khopland.sseupdate.autoconfigure.SseUpdateAutoConfiguration;
import com.github.khopland.sseupdate.autoconfigure.SseUpdateController;
import com.github.khopland.sseupdate.local.LocalUpdateEventTransport;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;

import javax.sql.DataSource;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JdbcAndSseAutoConfigurationIntegrationTests {
    @Test
    void jdbcTransportIsAvailableBeforeTheSseRuntimeIsConfigured() {
        var dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1");

        new WebApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(
                        JdbcTransportAutoConfiguration.class,
                        LocalTransportAutoConfiguration.class,
                        SseUpdateAutoConfiguration.class
                ))
                .withBean(DataSource.class, () -> dataSource)
                .withPropertyValues(
                        "sse.update.transport=jdbc",
                        "sse.update.jdbc.initialize-schema=true",
                        "sse.update.jdbc.poll-interval=1h",
                        "sse.update.heartbeat-interval=1h"
                )
                .run(context -> {
                    assertThat(context).hasSingleBean(UpdateEventTransport.class);
                    assertThat(context).hasSingleBean(JdbcUpdateEventTransport.class);
                    assertThat(context).doesNotHaveBean(LocalUpdateEventTransport.class);
                    assertThat(context).hasSingleBean(SseUpdatePublisher.class);
                    assertThat(context).hasSingleBean(SseUpdateController.class);
                });
    }
}
