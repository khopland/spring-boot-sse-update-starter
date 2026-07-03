package com.github.khopland.sseupdate.jdbc;

import com.github.khopland.sseupdate.SseUpdateEvent;
import com.github.khopland.sseupdate.UpdateEventTransport;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

/**
 * Append-only JDBC broadcast log with an independent cursor for each application instance.
 * Delivery is at-least-once: an event can be repeated when processing succeeds but cursor persistence fails.
 */
public final class JdbcUpdateEventTransport implements UpdateEventTransport {
    private static final Log logger = LogFactory.getLog(JdbcUpdateEventTransport.class);

    private record EventRow(long sequenceId, String payload) {}
    private record ConsumerState(long sequenceId, Instant lastSeenAt) {}

    private final JdbcTemplate jdbcTemplate;
    private final SseUpdateJdbcProperties properties;
    private final JdbcUpdateEventCodec codec = new JdbcUpdateEventCodec();
    private final String consumerId;
    private final AtomicBoolean subscribed = new AtomicBoolean();
    private final AtomicLong cursor = new AtomicLong();
    private final AtomicLong nextCleanupAt = new AtomicLong();

    public JdbcUpdateEventTransport(DataSource dataSource, SseUpdateJdbcProperties properties) {
        this.jdbcTemplate = new JdbcTemplate(Objects.requireNonNull(dataSource, "dataSource must not be null"));
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
        this.consumerId = hasText(properties.getConsumerId())
                ? properties.getConsumerId().trim()
                : UUID.randomUUID().toString();
        validateProperties(properties);
    }

    @Override
    public void publish(SseUpdateEvent event) {
        Objects.requireNonNull(event, "event must not be null");
        try {
            jdbcTemplate.update(
                    """
                    INSERT INTO sse_update_event(stream_name, event_id, payload, created_at)
                    VALUES (?, ?, ?, ?)
                    """,
                    properties.getStream(),
                    event.eventId(),
                    codec.encode(event),
                    Timestamp.from(Instant.now())
            );
        } catch (DuplicateKeyException ignored) {
            // Retrying the same event ID is idempotent.
        }
    }

    @Override
    public AutoCloseable subscribe(Consumer<SseUpdateEvent> consumer) {
        Objects.requireNonNull(consumer, "consumer must not be null");
        if (!subscribed.compareAndSet(false, true)) {
            throw new IllegalStateException("JDBC update transport already has a subscriber");
        }

        try {
            cursor.set(loadOrCreateCursor());
        } catch (RuntimeException exception) {
            subscribed.set(false);
            throw exception;
        }

        var executor = Executors.newSingleThreadScheduledExecutor(task -> {
            var thread = new Thread(task, "sse-update-jdbc-poller");
            thread.setDaemon(true);
            return thread;
        });
        var intervalMillis = Math.max(properties.getPollInterval().toMillis(), 1);
        executor.scheduleWithFixedDelay(
                () -> pollSafely(consumer),
                0,
                intervalMillis,
                TimeUnit.MILLISECONDS
        );

        return () -> {
            if (subscribed.compareAndSet(true, false)) {
                executor.shutdownNow();
                executor.awaitTermination(5, TimeUnit.SECONDS);
                releaseCursor();
            }
        };
    }

    private void pollSafely(Consumer<SseUpdateEvent> consumer) {
        if (!subscribed.get()) return;
        try {
            poll(consumer);
            cleanupIfDue();
        } catch (Exception exception) {
            logger.warn("Could not poll the SSE update event log; the batch will be retried", exception);
        }
    }

    private void poll(Consumer<SseUpdateEvent> consumer) {
        var rows = jdbcTemplate.query(
                """
                SELECT sequence_id, payload
                FROM sse_update_event
                WHERE stream_name = ? AND sequence_id > ?
                ORDER BY sequence_id
                LIMIT ?
                """,
                (resultSet, rowNumber) -> new EventRow(
                        resultSet.getLong("sequence_id"),
                        resultSet.getString("payload")
                ),
                properties.getStream(),
                cursor.get(),
                properties.getBatchSize()
        );

        var newCursor = cursor.get();
        for (var row : rows) {
            consumer.accept(codec.decode(row.payload()));
            newCursor = row.sequenceId();
        }
        cursor.set(newCursor);
        touchCursor(newCursor);
    }

    private long loadOrCreateCursor() {
        List<ConsumerState> existing = jdbcTemplate.query(
                """
                SELECT last_sequence_id, last_seen_at
                FROM sse_update_consumer
                WHERE stream_name = ? AND consumer_id = ?
                """,
                (resultSet, rowNumber) -> new ConsumerState(
                        resultSet.getLong("last_sequence_id"),
                        resultSet.getTimestamp("last_seen_at").toInstant()
                ),
                properties.getStream(),
                consumerId
        );
        if (!existing.isEmpty()) {
            var state = existing.getFirst();
            var activeSince = Instant.now().minus(properties.getConsumerTimeout());
            if (state.lastSeenAt().isAfter(activeSince)) {
                throw new IllegalStateException(
                        "JDBC consumer ID is already active and must be unique per instance: " + consumerId
                );
            }
            touchCursor(state.sequenceId());
            return state.sequenceId();
        }

        var latest = jdbcTemplate.queryForObject(
                "SELECT COALESCE(MAX(sequence_id), 0) FROM sse_update_event WHERE stream_name = ?",
                Long.class,
                properties.getStream()
        );
        var initialCursor = latest == null ? 0L : latest;
        try {
            jdbcTemplate.update(
                    """
                    INSERT INTO sse_update_consumer(stream_name, consumer_id, last_sequence_id, last_seen_at)
                    VALUES (?, ?, ?, ?)
                    """,
                    properties.getStream(),
                    consumerId,
                    initialCursor,
                    Timestamp.from(Instant.now())
            );
        } catch (DuplicateKeyException duplicateConsumer) {
            throw new IllegalStateException(
                    "JDBC consumer ID must be unique for every running application instance: " + consumerId,
                    duplicateConsumer
            );
        }
        return initialCursor;
    }

    private void touchCursor(long lastSequenceId) {
        jdbcTemplate.update(
                """
                UPDATE sse_update_consumer
                SET last_sequence_id = ?, last_seen_at = ?
                WHERE stream_name = ? AND consumer_id = ?
                """,
                lastSequenceId,
                Timestamp.from(Instant.now()),
                properties.getStream(),
                consumerId
        );
    }

    private void releaseCursor() {
        jdbcTemplate.update(
                """
                UPDATE sse_update_consumer
                SET last_sequence_id = ?, last_seen_at = ?
                WHERE stream_name = ? AND consumer_id = ?
                """,
                cursor.get(),
                Timestamp.from(Instant.EPOCH),
                properties.getStream(),
                consumerId
        );
    }

    private void cleanupIfDue() {
        var now = System.currentTimeMillis();
        if (now < nextCleanupAt.get()) return;
        nextCleanupAt.set(now + properties.getCleanupInterval().toMillis());

        var activeSince = Timestamp.from(Instant.now().minus(properties.getConsumerTimeout()));
        var minimumCursor = jdbcTemplate.queryForObject(
                """
                SELECT MIN(last_sequence_id)
                FROM sse_update_consumer
                WHERE stream_name = ? AND last_seen_at >= ?
                """,
                Long.class,
                properties.getStream(),
                activeSince
        );
        if (minimumCursor != null) {
            jdbcTemplate.update(
                    """
                    DELETE FROM sse_update_event
                    WHERE stream_name = ? AND sequence_id <= ? AND created_at < ?
                    """,
                    properties.getStream(),
                    minimumCursor,
                    Timestamp.from(Instant.now().minus(properties.getRetention()))
            );
        }
        jdbcTemplate.update(
                "DELETE FROM sse_update_consumer WHERE stream_name = ? AND last_seen_at < ?",
                properties.getStream(),
                activeSince
        );
    }

    String consumerId() {
        return consumerId;
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static void validateProperties(SseUpdateJdbcProperties properties) {
        if (!hasText(properties.getStream())) throw new IllegalArgumentException("stream must not be blank");
        if (properties.getBatchSize() < 1) throw new IllegalArgumentException("batchSize must be at least 1");
        if (properties.getPollInterval().isNegative() || properties.getPollInterval().isZero()) {
            throw new IllegalArgumentException("pollInterval must be positive");
        }
        if (properties.getCleanupInterval().isNegative() || properties.getCleanupInterval().isZero()) {
            throw new IllegalArgumentException("cleanupInterval must be positive");
        }
        if (properties.getConsumerTimeout().isNegative() || properties.getConsumerTimeout().isZero()) {
            throw new IllegalArgumentException("consumerTimeout must be positive");
        }
        if (properties.getRetention().isNegative()) {
            throw new IllegalArgumentException("retention must not be negative");
        }
    }
}
