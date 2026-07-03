package com.github.khopland.sseupdate.local;

import com.github.khopland.sseupdate.SseUpdateEvent;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LocalUpdateEventTransportTests {
    @Test
    void publishesToEverySubscriberAndSupportsUnsubscribe() throws Exception {
        var transport = new LocalUpdateEventTransport();
        var first = new ArrayList<SseUpdateEvent>();
        var second = new ArrayList<SseUpdateEvent>();
        var firstSubscription = transport.subscribe(first::add);
        transport.subscribe(second::add);
        var firstEvent = new SseUpdateEvent("tasks", "updated");
        var secondEvent = new SseUpdateEvent(
                "tasks", "updated", null, null, null, "second", null
        );

        transport.publish(firstEvent);
        firstSubscription.close();
        transport.publish(secondEvent);

        assertEquals(List.of(firstEvent), first);
        assertEquals(List.of(firstEvent, secondEvent), second);
    }
}
