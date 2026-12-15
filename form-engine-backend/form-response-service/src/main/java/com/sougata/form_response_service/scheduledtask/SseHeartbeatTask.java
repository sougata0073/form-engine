package com.sougata.form_response_service.scheduledtask;

import com.sougata.form_response_service.service.streaming.FormResponseSseService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class SseHeartbeatTask {

    private final FormResponseSseService formResponseSseService;

    @Scheduled(fixedDelay = 5, initialDelay = 5, timeUnit = TimeUnit.SECONDS)
    public void sendHeartbeat() {
        formResponseSseService.sendHeartBeatOrRemove();
    }

}
