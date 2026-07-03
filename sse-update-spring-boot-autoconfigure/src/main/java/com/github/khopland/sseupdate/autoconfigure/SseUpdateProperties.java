package com.github.khopland.sseupdate.autoconfigure;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("sse.update")
public class SseUpdateProperties {
    /** Whether SSE update auto-configuration is enabled. */
    private boolean enabled = true;

    /** Transport used to distribute updates between application instances. */
    private String transport = "local";

    /** Whether Micrometer metrics are registered when Micrometer is available. */
    private boolean metricsEnabled = true;

    /** Whether a health indicator is registered when Spring Boot health support is available. */
    private boolean healthEnabled = true;

    /** HTTP endpoint used by clients to open the event stream. */
    private String endpoint = "/sse/updates";

    /** Interval between heartbeat events. */
    private Duration heartbeatInterval = Duration.ofSeconds(15);

    /** Maximum duration of one server-side SSE connection. */
    private Duration connectionTimeout = Duration.ofMinutes(30);

    /** Maximum number of concurrent SSE connections on one application instance. */
    private int maxConnections = 10_000;

    /** Request header containing the caller-generated client identifier. */
    private String clientIdHeader = "X-SSE-Client-ID";

    /** Whether the client identifier may be supplied as a query parameter. */
    private boolean allowClientIdQuery = true;

    /** Query parameter containing the client identifier when query support is enabled. */
    private String clientIdQueryParameter = "clientId";

    /** Query parameter containing a comma-separated list of channels. Empty means all channels. */
    private String channelsQueryParameter = "channels";

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getTransport() { return transport; }
    public void setTransport(String transport) { this.transport = transport; }
    public boolean isMetricsEnabled() { return metricsEnabled; }
    public void setMetricsEnabled(boolean metricsEnabled) { this.metricsEnabled = metricsEnabled; }
    public boolean isHealthEnabled() { return healthEnabled; }
    public void setHealthEnabled(boolean healthEnabled) { this.healthEnabled = healthEnabled; }
    public String getEndpoint() { return endpoint; }
    public void setEndpoint(String endpoint) { this.endpoint = endpoint; }
    public Duration getHeartbeatInterval() { return heartbeatInterval; }
    public void setHeartbeatInterval(Duration heartbeatInterval) { this.heartbeatInterval = heartbeatInterval; }
    public Duration getConnectionTimeout() { return connectionTimeout; }
    public void setConnectionTimeout(Duration connectionTimeout) { this.connectionTimeout = connectionTimeout; }
    public int getMaxConnections() { return maxConnections; }
    public void setMaxConnections(int maxConnections) { this.maxConnections = maxConnections; }
    public String getClientIdHeader() { return clientIdHeader; }
    public void setClientIdHeader(String clientIdHeader) { this.clientIdHeader = clientIdHeader; }
    public boolean isAllowClientIdQuery() { return allowClientIdQuery; }
    public void setAllowClientIdQuery(boolean allowClientIdQuery) { this.allowClientIdQuery = allowClientIdQuery; }
    public String getClientIdQueryParameter() { return clientIdQueryParameter; }
    public void setClientIdQueryParameter(String clientIdQueryParameter) { this.clientIdQueryParameter = clientIdQueryParameter; }
    public String getChannelsQueryParameter() { return channelsQueryParameter; }
    public void setChannelsQueryParameter(String channelsQueryParameter) { this.channelsQueryParameter = channelsQueryParameter; }
}
