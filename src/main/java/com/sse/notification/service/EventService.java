package com.sse.notification.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sse.notification.model.Event;
import com.sse.notification.model.UserSubscription;
import com.sse.notification.repository.EventRepository;
import com.sse.notification.repository.UserSubscriptionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class EventService {

    private static final Logger log = LoggerFactory.getLogger(EventService.class);
    private static final int REPLAY_LIMIT = 1000;

    private final EventRepository eventRepository;
    private final UserSubscriptionRepository subscriptionRepository;
    private final SseManager sseManager;
    private final ObjectMapper objectMapper;

    public EventService(EventRepository eventRepository,
                        UserSubscriptionRepository subscriptionRepository,
                        SseManager sseManager,
                        ObjectMapper objectMapper) {
        this.eventRepository = eventRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.sseManager = sseManager;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public Event publishEvent(String channel, String eventType, JsonNode payload) {
        String payloadStr;
        try {
            payloadStr = objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize payload", e);
        }
        Event event = new Event(channel, eventType, payloadStr);
        event = eventRepository.save(event);
        sseManager.broadcast(event);
        return event;
    }

    @Transactional
    public void subscribe(Integer userId, String channel) {
        if (!subscriptionRepository.existsByUserIdAndChannel(userId, channel)) {
            subscriptionRepository.save(new UserSubscription(userId, channel));
        }
    }

    @Transactional
    public void unsubscribe(Integer userId, String channel) {
        subscriptionRepository.deleteById(new com.sse.notification.model.UserSubscriptionId(userId, channel));
    }

    public boolean isSubscribed(Integer userId, String channel) {
        return subscriptionRepository.existsByUserIdAndChannel(userId, channel);
    }

    public List<String> getUserChannels(Integer userId) {
        return subscriptionRepository.findByUserId(userId)
                .stream()
                .map(UserSubscription::getChannel)
                .collect(Collectors.toList());
    }

    public List<Event> getEventsForReplay(List<String> channels, Long lastEventId) {
        return eventRepository.findEventsAfterId(channels, lastEventId);
    }

    public List<Event> getEventHistory(String channel, Optional<Long> afterId, int limit) {
        if (afterId.isPresent()) {
            return eventRepository.findByChannelAfterIdWithLimit(channel, afterId.get(), limit);
        }
        return eventRepository.findByChannelWithLimit(channel, limit);
    }

    public boolean userExists(Integer userId) {
        return subscriptionRepository.existsByUserIdAndChannel(userId, "notifications")
                || subscriptionRepository.existsByUserIdAndChannel(userId, "alerts")
                || !subscriptionRepository.findByUserId(userId).isEmpty();
    }
}
