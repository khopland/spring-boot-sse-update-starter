package com.github.khopland.sseupdate.jdbc;

import com.github.khopland.sseupdate.SseUpdateEvent;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers(disabledWithoutDocker = true)
class PostgresJdbcUpdateEventTransportIntegrationTests {
    @Container
    private static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Test
    void bundledSchemaAndPollingWorkOnPostgres() throws Exception {
        var dataSource = new PGSimpleDataSource();
        dataSource.setURL(postgres.getJdbcUrl());
        dataSource.setUser(postgres.getUsername());
        dataSource.setPassword(postgres.getPassword());
        JdbcUpdateSchema.initialize(dataSource);

        var properties = new SseUpdateJdbcProperties();
        properties.setConsumerId("postgres-test");
        properties.setPollInterval(Duration.ofMillis(25));
        properties.setCleanupInterval(Duration.ofHours(1));
        var transport = new JdbcUpdateEventTransport(dataSource, properties);
        var received = new CountDownLatch(1);

        try (var ignored = transport.subscribe(event -> received.countDown())) {
            transport.publish(new SseUpdateEvent("tasks", "updated"));
            assertThat(received.await(5, TimeUnit.SECONDS)).isTrue();
        }
    }
}
