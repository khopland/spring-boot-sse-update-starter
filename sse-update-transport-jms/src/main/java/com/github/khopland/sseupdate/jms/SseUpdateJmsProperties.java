package com.github.khopland.sseupdate.jms;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("sse.update.jms")
public class SseUpdateJmsProperties {
    /** JMS topic used to broadcast update events between application instances. */
    private String destination = "sse-updates";

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }
}
