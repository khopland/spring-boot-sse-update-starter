package com.github.khopland.sseupdate.jdbc;

import com.github.khopland.sseupdate.SseUpdateEvent;
import tools.jackson.databind.json.JsonMapper;

final class JdbcUpdateEventCodec {
    private final JsonMapper jsonMapper = JsonMapper.builder().findAndAddModules().build();

    String encode(SseUpdateEvent event) {
        try {
            return jsonMapper.writeValueAsString(event);
        } catch (Exception exception) {
            throw new IllegalArgumentException("Could not serialize SSE update event", exception);
        }
    }

    SseUpdateEvent decode(String json) {
        try {
            return jsonMapper.readValue(json, SseUpdateEvent.class);
        } catch (Exception exception) {
            throw new IllegalArgumentException("Could not deserialize SSE update event", exception);
        }
    }
}
