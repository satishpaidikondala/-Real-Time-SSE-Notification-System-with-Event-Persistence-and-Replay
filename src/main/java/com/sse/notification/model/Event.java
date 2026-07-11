package com.sse.notification.model;

import jakarta.persistence.*;
import org.hibernate.type.SqlTypes;
import org.hibernate.annotations.JdbcTypeCode;

import java.time.Instant;

@Entity
@Table(name = "events")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String channel;

    @Column(name = "event_type", nullable = false, length = 255)
    private String eventType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false)
    private String payload;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public Event() {}

    public Event(String channel, String eventType, String payload) {
        this.channel = channel;
        this.eventType = eventType;
        this.payload = payload;
    }

    public Long getId() { return id; }

    public String getChannel() { return channel; }

    public String getEventType() { return eventType; }

    public String getPayload() { return payload; }

    public Instant getCreatedAt() { return createdAt; }

    public void setId(Long id) { this.id = id; }

    public void setChannel(String channel) { this.channel = channel; }

    public void setEventType(String eventType) { this.eventType = eventType; }

    public void setPayload(String payload) { this.payload = payload; }

    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
