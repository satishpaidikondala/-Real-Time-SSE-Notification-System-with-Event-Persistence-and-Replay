package com.sse.notification.dto;

import com.fasterxml.jackson.databind.JsonNode;

public class PublishRequest {

    private String channel;
    private String eventType;
    private JsonNode payload;

    public String getChannel() { return channel; }

    public String getEventType() { return eventType; }

    public JsonNode getPayload() { return payload; }

    public void setChannel(String channel) { this.channel = channel; }

    public void setEventType(String eventType) { this.eventType = eventType; }

    public void setPayload(JsonNode payload) { this.payload = payload; }
}
