package com.sse.notification.dto;

import java.util.List;

public class EventHistoryResponse {

    private List<EventItem> events;

    public EventHistoryResponse(List<EventItem> events) {
        this.events = events;
    }

    public List<EventItem> getEvents() { return events; }

    public static class EventItem {
        private Long id;
        private String channel;
        private String eventType;
        private Object payload;
        private String createdAt;

        public EventItem(Long id, String channel, String eventType, Object payload, String createdAt) {
            this.id = id;
            this.channel = channel;
            this.eventType = eventType;
            this.payload = payload;
            this.createdAt = createdAt;
        }

        public Long getId() { return id; }
        public String getChannel() { return channel; }
        public String getEventType() { return eventType; }
        public Object getPayload() { return payload; }
        public String getCreatedAt() { return createdAt; }
    }
}
