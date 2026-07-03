package com.github.khopland.sseupdate;

import java.util.function.Consumer;

/**
 * Cluster transport extension point.
 *
 * <p>Implementations must deliver every published event to the consumer registered
 * by every running application instance. Competing-consumer queue behavior is not
 * sufficient because each instance owns a different set of SSE connections.</p>
 */
public interface UpdateEventTransport {
    /** Adds an update to the transport. */
    void publish(SseUpdateEvent event);

    /** Registers the one local consumer and returns a handle that removes it. */
    AutoCloseable subscribe(Consumer<SseUpdateEvent> consumer);
}
