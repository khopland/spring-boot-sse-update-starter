package com.github.khopland.sseupdate.autoconfigure;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;

class DefaultSseSubscriptionResolverTests {
    private final DefaultSseSubscriptionResolver resolver =
            new DefaultSseSubscriptionResolver(new SseUpdateProperties());

    @Test
    void prefersHeaderClientIdAndParsesChannels() {
        var request = new MockHttpServletRequest();
        request.addHeader("X-SSE-Client-ID", "browser-1");
        request.addParameter("clientId", "query-client");
        request.addParameter("channels", "tasks, orders, tasks");

        var subscription = resolver.resolve(request);

        assertThat(subscription.clientId()).isEqualTo("browser-1");
        assertThat(subscription.channels()).containsExactlyInAnyOrder("tasks", "orders");
        assertThat(subscription.accepts("tasks")).isTrue();
        assertThat(subscription.accepts("documents")).isFalse();
    }

    @Test
    void usesQueryClientIdForNativeEventSourceClients() {
        var request = new MockHttpServletRequest();
        request.addParameter("clientId", "event-source-client");

        var subscription = resolver.resolve(request);

        assertThat(subscription.clientId()).isEqualTo("event-source-client");
        assertThat(subscription.accepts("any-channel")).isTrue();
    }
}
