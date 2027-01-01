package com.sougata.form_response_service.service.streaming;

import com.sougata.form_engine.constant.SseNames;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;

@Service
@Slf4j
public class FormResponseSseService {

    private final Map<UUID, CopyOnWriteArrayList<SseEmitter>> emittersMap = new ConcurrentHashMap<>();
    private final Map<UUID, ScheduledFuture<?>> pendingTasksMap = new ConcurrentHashMap<>();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);

    private static final long FORM_RESPONSE_CHANGE_DEBOUNCE_DELAY_MS = 5000; // 5 seconds

    public SseEmitter onFormResponseChangeSubscribe(UUID formId, UUID userId) {

        log.info("User {} subscribed to form response changes for formId: {}", userId, formId);

        var emitter = new SseEmitter(0L);

        Runnable cleanup = () -> {
            var emitters = emittersMap.get(formId);

            if (emitters != null) {
                emitters.remove(emitter);

                if (emitters.isEmpty()) {
                    emittersMap.remove(formId);
                }
            }
        };

        emitter.onCompletion(cleanup);
        emitter.onTimeout(cleanup);
        emitter.onError(ex -> cleanup.run());

        emittersMap.compute(formId, (key, oldEmitters) -> {

            var newEmitters = oldEmitters == null ? new CopyOnWriteArrayList<SseEmitter>() : oldEmitters;

            newEmitters.add(emitter);

            return newEmitters;
        });

        return emitter;
    }

    public void emitFormResponseChange(UUID formId) {
        pendingTasksMap.computeIfAbsent(formId, key -> scheduler.schedule(() -> {
            pendingTasksMap.remove(formId);

            var emitters = emittersMap.get(formId);

            if (emitters != null) {
                emitters.forEach(emitter -> {
                    try {
                        emitter.send(
                                SseEmitter.event()
                                        .name(SseNames.FORM_RESPONSE_CHANGED)
                                        .data("Form response changed for Form ID: " + formId)
                        );
                    } catch (IOException e) {

                        log.warn("Failed to send SSE event to emitter for formId: {}. Removing emitter. Error: {}", formId, e.getMessage());

                        // ConcurrentModificationException will not be thrown as using CopyOnWriteArrayList
                        // Because it iterates over a snapshot of the list
                        emitters.remove(emitter);
                    }
                });
            }

        }, FORM_RESPONSE_CHANGE_DEBOUNCE_DELAY_MS, TimeUnit.MILLISECONDS));
    }

    public void sendHeartBeatOrRemove() {

        log.info("Sending heartbeat to all SSE emitters or removing inactive ones.");

        emittersMap.forEach((formId, emitters) ->
                emitters.forEach(emitter -> {
                    try {
                        emitter.send(
                                SseEmitter.event()
                                        .name(SseNames.HEARTBEAT)
                        );
                    } catch (IOException ex) {

                        log.warn("Failed to send heartbeat to emitter for formId: {}. Removing emitter. Error: {}", formId, ex.getMessage());

                        emitters.remove(emitter);
                    }
                }));
    }

    @PreDestroy
    public void preDestroy() {
        scheduler.shutdownNow();

        log.info("FormResponseSseService is shutting down. All scheduled tasks are cancelled.");
    }

}
