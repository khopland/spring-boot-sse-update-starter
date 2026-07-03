package com.github.khopland.sseupdate.jdbc;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("sse.update.jdbc")
public class SseUpdateJdbcProperties {
    /** Logical event stream shared by application instances. */
    private String stream = "sse-updates";

    /** Unique identifier for this application instance. A random identifier is used when empty. */
    private String consumerId;

    /** Delay between event-log polls. */
    private Duration pollInterval = Duration.ofMillis(500);

    /** Maximum number of events read in one poll. */
    private int batchSize = 100;

    /** Minimum time an acknowledged event remains in the event log. */
    private Duration retention = Duration.ofHours(1);

    /** Time after which a silent application instance no longer blocks event cleanup. */
    private Duration consumerTimeout = Duration.ofMinutes(2);

    /** Delay between retention cleanup attempts. */
    private Duration cleanupInterval = Duration.ofMinutes(1);

    /** Whether the adapter creates its tables from the bundled schema. */
    private boolean initializeSchema;

    public String getStream() { return stream; }
    public void setStream(String stream) { this.stream = stream; }
    public String getConsumerId() { return consumerId; }
    public void setConsumerId(String consumerId) { this.consumerId = consumerId; }
    public Duration getPollInterval() { return pollInterval; }
    public void setPollInterval(Duration pollInterval) { this.pollInterval = pollInterval; }
    public int getBatchSize() { return batchSize; }
    public void setBatchSize(int batchSize) { this.batchSize = batchSize; }
    public Duration getRetention() { return retention; }
    public void setRetention(Duration retention) { this.retention = retention; }
    public Duration getConsumerTimeout() { return consumerTimeout; }
    public void setConsumerTimeout(Duration consumerTimeout) { this.consumerTimeout = consumerTimeout; }
    public Duration getCleanupInterval() { return cleanupInterval; }
    public void setCleanupInterval(Duration cleanupInterval) { this.cleanupInterval = cleanupInterval; }
    public boolean isInitializeSchema() { return initializeSchema; }
    public void setInitializeSchema(boolean initializeSchema) { this.initializeSchema = initializeSchema; }
}
