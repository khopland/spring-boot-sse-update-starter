package com.github.khopland.sseupdate.jms;

import com.github.khopland.sseupdate.SseUpdateEvent;
import org.apache.activemq.artemis.core.config.impl.ConfigurationImpl;
import org.apache.activemq.artemis.core.server.embedded.EmbeddedActiveMQ;
import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

class JmsUpdateEventTransportIntegrationTests {
    private static EmbeddedActiveMQ broker;
    private static ActiveMQConnectionFactory connectionFactory;

    @BeforeAll
    static void startBroker() throws Exception {
        var configuration = new ConfigurationImpl()
                .setPersistenceEnabled(false)
                .setSecurityEnabled(false)
                .addAcceptorConfiguration("in-vm", "vm://0");
        broker = new EmbeddedActiveMQ().setConfiguration(configuration);
        broker.start();
        connectionFactory = new ActiveMQConnectionFactory("vm://0");
    }

    @AfterAll
    static void stopBroker() throws Exception {
        connectionFactory.close();
        broker.stop();
    }

    @Test
    void broadcastsOneEventToEveryApplicationInstance() throws Exception {
        var firstTransport = new JmsUpdateEventTransport(connectionFactory, "updates.integration");
        var secondTransport = new JmsUpdateEventTransport(connectionFactory, "updates.integration");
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
            awaitSubscribers();
            var event = new SseUpdateEvent("tasks", "updated", "42", "browser-1");

            firstTransport.publish(event);

            assertThat(receivedByBoth.await(5, TimeUnit.SECONDS)).isTrue();
            assertThat(firstEvents).containsExactly(event);
            assertThat(secondEvents).containsExactly(event);
        }
    }

    private static void awaitSubscribers() throws InterruptedException {
        // DefaultMessageListenerContainer establishes topic consumers asynchronously.
        Thread.sleep(250);
    }
}
