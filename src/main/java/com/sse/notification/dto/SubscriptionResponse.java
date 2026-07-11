package com.sse.notification.dto;

public class SubscriptionResponse {

    private String status;
    private Integer userId;
    private String channel;

    public SubscriptionResponse(String status, Integer userId, String channel) {
        this.status = status;
        this.userId = userId;
        this.channel = channel;
    }

    public String getStatus() { return status; }

    public Integer getUserId() { return userId; }

    public String getChannel() { return channel; }
}
