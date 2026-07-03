package com.github.khopland.sse_update;

import com.github.khopland.sseupdate.SseUpdatePublisher;
import com.github.khopland.sseupdate.UpdateEventTransport;
import com.github.khopland.sseupdate.autoconfigure.SseEmitterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:sse-update;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class SseUpdateApplicationTests {
    @Autowired private SseUpdatePublisher publisher;
    @Autowired private UpdateEventTransport transport;
    @Autowired private SseEmitterRegistry registry;

    @Test
    void starterAutoConfigurationLoadsInTheSample() {
        assertNotNull(publisher);
        assertNotNull(transport);
        assertNotNull(registry);
    }
}
