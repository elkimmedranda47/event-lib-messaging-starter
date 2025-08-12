package com.main_group_ekn47.eventlib.core;

import com.fasterxml.jackson.databind.JsonNode;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

public class MessageSerializer {

    private final ObjectMapper objectMapper;

    public MessageSerializer() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    public JsonNode serialize(Object event) {
        return objectMapper.valueToTree(event);
    }

    public <T> T deserialize(String payload, Class<T> eventType) {
        try {
            return objectMapper.readValue(payload, eventType);
        } catch (Exception e) {
            throw new RuntimeException("Error deserializing event: " + eventType.getName(), e);
        }
    }
}