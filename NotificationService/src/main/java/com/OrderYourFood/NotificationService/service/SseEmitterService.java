package com.OrderYourFood.NotificationService.service;

import com.OrderYourFood.NotificationService.dto.NotificationEventDto;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class SseEmitterService {

    private static final Logger log = LoggerFactory.getLogger(SseEmitterService.class);

    // Maps recipientId -> list of active SSE connections (supports multiple tabs/devices per user)
    private final Map<String, List<SseEmitter>> userEmitters = new ConcurrentHashMap<>();

    // 30-minute timeout (0L = infinite, though finite timeouts + frontend auto-reconnect are safer)
    private static final long SSE_TIMEOUT_MS = 30 * 60 * 1000L;

    public SseEmitter createEmitter(String recipientId) {
        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT_MS);

        userEmitters.computeIfAbsent(recipientId, key -> new CopyOnWriteArrayList<>()).add(emitter);
        log.info("Registered SSE emitter for user: {}", recipientId);

        // Clean up when connection closes, times out, or errors
        emitter.onCompletion(() -> removeEmitter(recipientId, emitter));
        emitter.onTimeout(() -> {
            emitter.complete();
            removeEmitter(recipientId, emitter);
        });
        emitter.onError(throwable -> {
            log.debug("SSE error for user {}: {}", recipientId, throwable.getMessage());
            removeEmitter(recipientId, emitter);
        });

        // Send an initial handshake event so the client/gateway knows the stream is live
        try {
            emitter.send(SseEmitter.event()
                    .name("CONNECTED")
                    .data("SSE stream established for user " + recipientId));
        } catch (IOException e) {
            removeEmitter(recipientId, emitter);
        }

        return emitter;
    }

    public boolean sendToUser(String recipientId, NotificationEventDto event) {
        List<SseEmitter> emitters = userEmitters.get(recipientId);
        if (emitters == null || emitters.isEmpty()) {
            // Normal in a multi-instance setup: another instance holds this user's connection
            log.debug("No active emitters on this instance for user: {}", recipientId);
            return false;
        }
        for (SseEmitter emitter : emitters) {
            sendEvent(recipientId, emitter, event);
        }
        if(emitters.isEmpty()){// that implies that dead emitters ,
            return false;
        }
        return true;
    }

    public void sendToAll(NotificationEventDto event) {
        userEmitters.forEach((recipientId, emitters) -> {
            for (SseEmitter emitter : emitters) {
                sendEvent(recipientId, emitter, event);
            }
        });
    }

    private void sendEvent(String recipientId, SseEmitter emitter, NotificationEventDto event) {
        try {
            emitter.send(SseEmitter.event()
                    .id(event.eventId())
                    .name(event.type())
                    .data(event, MediaType.APPLICATION_JSON));
        } catch (IOException e) {
            log.warn("Failed to send SSE event to user {}, removing dead emitter", recipientId);
            removeEmitter(recipientId, emitter);
        }
    }

    private void removeEmitter(String recipientId, SseEmitter emitter) {
        List<SseEmitter> emitters = userEmitters.get(recipientId);
        if (emitters != null) {
            emitters.remove(emitter);
            if (emitters.isEmpty()) {
                userEmitters.remove(recipientId);
            }
        }
        log.info("Removed SSE emitter for user: {}", recipientId);
    }

    @Scheduled(fixedRate = 25000) // Runs every 25 seconds (well under standard 60s gateway idle timeouts)
    public void sendHeartbeat() {
        if (userEmitters.isEmpty()) {
            return;
        }

        userEmitters.forEach((recipientId, emitters) -> {
            for (SseEmitter emitter : emitters) {
                try {
                    emitter.send(SseEmitter.event().comment("heartbeat"));
                } catch (IOException e) {
                    log.debug("Heartbeat failed for user {}, removing dead emitter", recipientId);
                    removeEmitter(recipientId, emitter);
                }
            }
        });
    }
}
