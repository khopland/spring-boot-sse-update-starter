package com.github.khopland.sseupdate.autoconfigure;

import jakarta.servlet.http.HttpServletRequest;

import java.util.Arrays;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

final class DefaultSseSubscriptionResolver implements SseSubscriptionResolver {
    private final SseUpdateProperties properties;

    DefaultSseSubscriptionResolver(SseUpdateProperties properties) {
        this.properties = properties;
    }

    @Override
    public SseSubscription resolve(HttpServletRequest request) {
        var headerClientId = trimToEmpty(request.getHeader(properties.getClientIdHeader()));
        var queryClientId = properties.isAllowClientIdQuery()
                ? trimToEmpty(request.getParameter(properties.getClientIdQueryParameter()))
                : "";
        var clientId = !headerClientId.isBlank() ? headerClientId : queryClientId;
        if (clientId.isBlank()) {
            clientId = UUID.randomUUID().toString();
        }

        var channels = parseChannels(request.getParameter(properties.getChannelsQueryParameter()));
        return new SseSubscription(clientId, channels);
    }

    private static Set<String> parseChannels(String value) {
        if (value == null || value.isBlank()) return Set.of();
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(channel -> !channel.isEmpty())
                .collect(Collectors.toUnmodifiableSet());
    }

    private static String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
