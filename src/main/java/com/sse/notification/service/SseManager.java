package com.sse.notification.service;

import com.sse.notification.model.Event;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

@Service
public class SseManager {

    private static final Logger log = LoggerFactory.getLogger(SseManager.class);

    private final Map<String, Set<SseEmitter>> channelEmitters = new ConcurrentHashMap<>();

    public void register(String channel, SseEmitter emitter) {
        channelEmitters.computeIfAbsent(channel, k -> new CopyOnWriteArraySet<>()).add(emitter);
        emitter.onCompletion(() -> remove(channel, emitter));
        emitter.onTimeout(() -> remove(channel, emitter));
        emitter.onError(e -> remove(channel, emitter));
    }

    public void remove(String channel, SseEmitter emitter) {
        Set<SseEmitter> emitters = channelEmitters.get(channel);
        if (emitters != null) {
            emitters.remove(emitter);
            if (emitters.isEmpty()) {
                channelEmitters.remove(channel);
            }
        }
    }

    public void broadcast(Event event) {
        Set<SseEmitter> emitters = channelEmitters.get(event.getChannel());
        if (emitters == null || emitters.isEmpty()) return;

        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event()
                        .id(String.valueOf(event.getId()))
                        .name(event.getEventType())
                        .data(event.getPayload()));
            } catch (IOException e) {
                remove(event.getChannel(), emitter);
            }
        }
    }

    public int getActiveConnectionCount() {
        return channelEmitters.values().stream()
                .mapToInt(Set::size)
                .sum();
    }
}
