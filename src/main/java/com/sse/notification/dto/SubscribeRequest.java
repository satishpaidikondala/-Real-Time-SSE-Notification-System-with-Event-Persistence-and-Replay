package com.sse.notification.dto;

public class SubscribeRequest {

    private Integer userId;
    private String channel;

    public Integer getUserId() { return userId; }

    public String getChannel() { return channel; }

    public void setUserId(Integer userId) { this.userId = userId; }

    public void setChannel(String channel) { this.channel = channel; }
}
