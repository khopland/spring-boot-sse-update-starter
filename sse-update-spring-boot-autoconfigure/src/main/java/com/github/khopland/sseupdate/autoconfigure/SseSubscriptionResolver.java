package com.github.khopland.sseupdate.autoconfigure;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Resolves the caller identity and allowed channels for an SSE connection.
 * Applications can replace this bean to enforce authorization with their own security model.
 */
@FunctionalInterface
public interface SseSubscriptionResolver {
    SseSubscription resolve(HttpServletRequest request);
}
