package com.github.khopland.sseupdate.autoconfigure;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
public class SseUpdateController {
    private final SseEmitterRegistry registry;
    private final SseSubscriptionResolver subscriptionResolver;

    public SseUpdateController(
            SseEmitterRegistry registry,
            SseSubscriptionResolver subscriptionResolver
    ) {
        this.registry = registry;
        this.subscriptionResolver = subscriptionResolver;
    }

    @GetMapping(value = "${sse.update.endpoint:/sse/updates}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter updates(HttpServletRequest request) {
        return registry.open(subscriptionResolver.resolve(request));
    }
}
