package com.sse.notification.model;

import java.io.Serializable;
import java.util.Objects;

public class UserSubscriptionId implements Serializable {

    private Integer userId;
    private String channel;

    public UserSubscriptionId() {}

    public UserSubscriptionId(Integer userId, String channel) {
        this.userId = userId;
        this.channel = channel;
    }

    public Integer getUserId() { return userId; }

    public String getChannel() { return channel; }

    public void setUserId(Integer userId) { this.userId = userId; }

    public void setChannel(String channel) { this.channel = channel; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserSubscriptionId that = (UserSubscriptionId) o;
        return Objects.equals(userId, that.userId) && Objects.equals(channel, that.channel);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, channel);
    }
}
