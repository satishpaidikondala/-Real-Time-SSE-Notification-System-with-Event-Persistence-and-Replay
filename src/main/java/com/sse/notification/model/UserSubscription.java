package com.sse.notification.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "user_subscriptions")
@IdClass(UserSubscriptionId.class)
public class UserSubscription {

    @Id
    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Id
    @Column(nullable = false, length = 255)
    private String channel;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public UserSubscription() {}

    public UserSubscription(Integer userId, String channel) {
        this.userId = userId;
        this.channel = channel;
    }

    public Integer getUserId() { return userId; }

    public String getChannel() { return channel; }

    public Instant getCreatedAt() { return createdAt; }

    public void setUserId(Integer userId) { this.userId = userId; }

    public void setChannel(String channel) { this.channel = channel; }

    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
