package com.github.khopland.sseupdate.jdbc;

import com.github.khopland.sseupdate.SseUpdateEvent;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JdbcUpdateEventTransportIntegrationTests {
    private JdbcDataSource dataSource;

    @BeforeEach
    void createDatabase() {
        dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1");
        JdbcUpdateSchema.initialize(dataSource);
    }

    @Test
    void broadcastsOneEventToEveryApplicationInstance() throws Exception {
        var firstTransport = new JdbcUpdateEventTransport(dataSource, properties("instance-1"));
        var secondTransport = new JdbcUpdateEventTransport(dataSource, properties("instance-2"));
        List<SseUpdateEvent> firstEvents = new CopyOnWriteArrayList<>();
        List<SseUpdateEvent> secondEvents = new CopyOnWriteArrayList<>();
        var receivedByBoth = new CountDownLatch(2);

        try (var firstSubscription = firstTransport.subscribe(event -> {
            firstEvents.add(event);
            receivedByBoth.countDown();
        }); var secondSubscription = secondTransport.subscribe(event -> {
            secondEvents.add(event);
            receivedByBoth.countDown();
        })) {
            var event = new SseUpdateEvent("tasks", "updated", "42", "browser-1");

            firstTransport.publish(event);

            assertThat(receivedByBoth.await(5, TimeUnit.SECONDS)).isTrue();
            assertThat(firstEvents).containsExactly(event);
            assertThat(secondEvents).containsExactly(event);
        }
    }

    @Test
    void publishParticipatesInTheCallersTransaction() {
        var transport = new JdbcUpdateEventTransport(dataSource, properties("transaction-test"));
        var transaction = new TransactionTemplate(new DataSourceTransactionManager(dataSource));

        transaction.executeWithoutResult(status -> {
            transport.publish(new SseUpdateEvent("tasks", "updated"));
            status.setRollbackOnly();
        });

        var count = new JdbcTemplate(dataSource).queryForObject(
                "SELECT COUNT(*) FROM sse_update_event",
                Long.class
        );
        assertThat(count).isZero();
    }

    @Test
    void retryingTheSameEventIdIsIdempotent() {
        var transport = new JdbcUpdateEventTransport(dataSource, properties("idempotency-test"));
        var event = new SseUpdateEvent("tasks", "updated", null, null, null, "fixed-id", null);

        transport.publish(event);
        transport.publish(event);

        var count = new JdbcTemplate(dataSource).queryForObject(
                "SELECT COUNT(*) FROM sse_update_event",
                Long.class
        );
        assertThat(count).isEqualTo(1);
    }

    @Test
    void rejectsTwoActiveInstancesWithTheSameConsumerId() throws Exception {
        var first = new JdbcUpdateEventTransport(dataSource, properties("shared-instance"));
        var second = new JdbcUpdateEventTransport(dataSource, properties("shared-instance"));

        try (var ignored = first.subscribe(event -> {})) {
            assertThatThrownBy(() -> second.subscribe(event -> {}))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("must be unique");
        }
    }

    @Test
    void removesRetainedEventsOnlyAfterActiveInstancesAcknowledgeThem() throws Exception {
        var firstProperties = properties("cleanup-1");
        var secondProperties = properties("cleanup-2");
        firstProperties.setRetention(Duration.ZERO);
        secondProperties.setRetention(Duration.ZERO);
        firstProperties.setCleanupInterval(Duration.ofMillis(10));
        secondProperties.setCleanupInterval(Duration.ofMillis(10));
        var first = new JdbcUpdateEventTransport(dataSource, firstProperties);
        var second = new JdbcUpdateEventTransport(dataSource, secondProperties);
        var receivedByBoth = new CountDownLatch(2);

        try (var ignoredFirst = first.subscribe(event -> receivedByBoth.countDown());
             var ignoredSecond = second.subscribe(event -> receivedByBoth.countDown())) {
            first.publish(new SseUpdateEvent("tasks", "updated"));
            assertThat(receivedByBoth.await(5, TimeUnit.SECONDS)).isTrue();
            awaitEventCount(0);
        }
    }

    private void awaitEventCount(long expected) throws InterruptedException {
        var jdbcTemplate = new JdbcTemplate(dataSource);
        var deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        Long count;
        do {
            count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM sse_update_event", Long.class);
            if (count != null && count == expected) return;
            Thread.sleep(20);
        } while (System.nanoTime() < deadline);
        assertThat(count).isEqualTo(expected);
    }

    private static SseUpdateJdbcProperties properties(String consumerId) {
        var properties = new SseUpdateJdbcProperties();
        properties.setConsumerId(consumerId);
        properties.setPollInterval(Duration.ofMillis(20));
        properties.setCleanupInterval(Duration.ofHours(1));
        return properties;
    }
}
