package com.github.khopland.sseupdate.jms;

import com.github.khopland.sseupdate.SseUpdateEvent;
import com.github.khopland.sseupdate.UpdateEventTransport;
import jakarta.jms.ConnectionFactory;
import jakarta.jms.MessageListener;
import jakarta.jms.TextMessage;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.jms.listener.DefaultMessageListenerContainer;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/** Provider-neutral JMS topic transport. The application supplies the JMS ConnectionFactory. */
public final class JmsUpdateEventTransport implements UpdateEventTransport {
    private final ConnectionFactory connectionFactory;
    private final String destination;
    private final JmsTemplate jmsTemplate;
    private final JmsUpdateEventCodec codec;
    private final AtomicBoolean subscribed = new AtomicBoolean();

    public JmsUpdateEventTransport(ConnectionFactory connectionFactory, String destination) {
        this.connectionFactory = Objects.requireNonNull(connectionFactory, "connectionFactory must not be null");
        if (destination == null || destination.isBlank()) {
            throw new IllegalArgumentException("destination must not be blank");
        }
        this.destination = destination;
        this.jmsTemplate = new JmsTemplate(connectionFactory);
        this.jmsTemplate.setPubSubDomain(true);
        this.codec = new JmsUpdateEventCodec();
    }

    @Override
    public void publish(SseUpdateEvent event) {
        var json = codec.encode(Objects.requireNonNull(event, "event must not be null"));
        jmsTemplate.send(destination, session -> session.createTextMessage(json));
    }

    @Override
    public AutoCloseable subscribe(Consumer<SseUpdateEvent> consumer) {
        Objects.requireNonNull(consumer, "consumer must not be null");
        if (!subscribed.compareAndSet(false, true)) {
            throw new IllegalStateException("JMS update transport already has a subscriber");
        }

        var container = new DefaultMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.setDestinationName(destination);
        container.setPubSubDomain(true);
        container.setMessageListener((MessageListener) message -> {
            if (!(message instanceof TextMessage textMessage)) {
                throw new IllegalArgumentException("SSE update topic only supports JMS TextMessage payloads");
            }
            try {
                consumer.accept(codec.decode(textMessage.getText()));
            } catch (Exception exception) {
                throw new IllegalArgumentException("Could not consume SSE update message", exception);
            }
        });

        try {
            container.afterPropertiesSet();
            container.start();
        } catch (RuntimeException exception) {
            subscribed.set(false);
            container.destroy();
            throw exception;
        }

        return () -> {
            try {
                container.stop();
            } finally {
                container.destroy();
                subscribed.set(false);
            }
        };
    }
}
