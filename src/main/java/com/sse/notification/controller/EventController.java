package com.sse.notification.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sse.notification.dto.*;
import com.sse.notification.model.Event;
import com.sse.notification.service.EventService;
import com.sse.notification.service.SseManager;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@RestController
public class EventController {

    private static final Logger log = LoggerFactory.getLogger(EventController.class);
    private static final long HEARTBEAT_INTERVAL_MS = 30000;

    private final EventService eventService;
    private final SseManager sseManager;
    private final ObjectMapper objectMapper;

    public EventController(EventService eventService, SseManager sseManager, ObjectMapper objectMapper) {
        this.eventService = eventService;
        this.sseManager = sseManager;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "ok"));
    }

    @PostMapping("/api/events/publish")
    public ResponseEntity<Void> publish(@RequestBody PublishRequest request) {
        if (request.getChannel() == null || request.getEventType() == null || request.getPayload() == null) {
            return ResponseEntity.badRequest().build();
        }
        eventService.publishEvent(request.getChannel(), request.getEventType(), request.getPayload());
        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }

    @PostMapping("/api/events/channels/subscribe")
    public ResponseEntity<?> subscribe(@RequestBody SubscribeRequest request) {
        if (request.getUserId() == null || request.getChannel() == null) {
            return ResponseEntity.badRequest().body(new ErrorResponse("Missing required fields: userId, channel"));
        }
        eventService.subscribe(request.getUserId(), request.getChannel());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new SubscriptionResponse("subscribed", request.getUserId(), request.getChannel()));
    }

    @PostMapping("/api/events/channels/unsubscribe")
    public ResponseEntity<?> unsubscribe(@RequestBody SubscribeRequest request) {
        if (request.getUserId() == null || request.getChannel() == null) {
            return ResponseEntity.badRequest().body(new ErrorResponse("Missing required fields: userId, channel"));
        }
        eventService.unsubscribe(request.getUserId(), request.getChannel());
        return ResponseEntity.ok(new SubscriptionResponse("unsubscribed", request.getUserId(), request.getChannel()));
    }

    @GetMapping("/api/events/stream")
    public SseEmitter stream(@RequestParam Integer userId,
                             @RequestParam String channels,
                             HttpServletRequest request) {
        if (userId == null || channels == null) {
            throw new IllegalArgumentException("Missing required query parameters: userId, channels");
        }

        List<String> channelList = Arrays.stream(channels.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());

        for (String channel : channelList) {
            if (!eventService.isSubscribed(userId, channel)) {
                throw new SecurityException("User " + userId + " is not subscribed to channel: " + channel);
            }
        }

        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);

        // Event replay — check Last-Event-ID header
        String lastEventIdHeader = request.getHeader("Last-Event-ID");
        if (lastEventIdHeader != null && !lastEventIdHeader.isEmpty()) {
            try {
                Long afterId = Long.parseLong(lastEventIdHeader);
                List<Event> missedEvents = eventService.getEventsForReplay(channelList, afterId);
                for (Event event : missedEvents) {
                    emitter.send(SseEmitter.event()
                            .id(String.valueOf(event.getId()))
                            .name(event.getEventType())
                            .data(event.getPayload()));
                }
            } catch (Exception e) {
                log.error("Replay error: {}", e.getMessage());
            }
        }

        // Register emitter with each requested channel
        for (String channel : channelList) {
            sseManager.register(channel, emitter);
        }

        // Send heartbeat every 30 seconds
        ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
        executor.scheduleAtFixedRate(() -> {
            try {
                emitter.send(SseEmitter.event().comment(" heartbeat"));
            } catch (IOException e) {
                executor.shutdown();
            }
        }, HEARTBEAT_INTERVAL_MS, HEARTBEAT_INTERVAL_MS, TimeUnit.MILLISECONDS);

        emitter.onCompletion(executor::shutdown);
        emitter.onTimeout(executor::shutdown);

        return emitter;
    }

    @GetMapping("/api/events/history")
    public ResponseEntity<?> history(@RequestParam String channel,
                                     @RequestParam Optional<Long> afterId,
                                     @RequestParam(defaultValue = "50") int limit) {
        if (channel == null) {
            return ResponseEntity.badRequest().body(new ErrorResponse("Missing required query parameter: channel"));
        }

        List<Event> events = eventService.getEventHistory(channel, afterId, limit);
        List<EventHistoryResponse.EventItem> items = events.stream()
                .map(e -> {
                    Object payload;
                    try {
                        payload = objectMapper.readValue(e.getPayload(), JsonNode.class);
                    } catch (Exception ex) {
                        payload = e.getPayload();
                    }
                    return new EventHistoryResponse.EventItem(
                            e.getId(), e.getChannel(), e.getEventType(),
                            payload, e.getCreatedAt().toString());
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(new EventHistoryResponse(items));
    }

    @GetMapping("/api/events/connections")
    public ResponseEntity<Map<String, Integer>> connections() {
        return ResponseEntity.ok(Map.of("activeConnections", sseManager.getActiveConnectionCount()));
    }
}
