package com.netty.monitor.service;

import com.netty.monitor.dto.BoilerTelemetryDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class MonitoringService {

    public void broadcastFilteredPacket(BoilerTelemetryDto dto) {
        // Here you would typically use SimpMessagingTemplate to push to WebSockets
        log.info("BROADCASTING TO WEB UI -> Device: {}, Payload: {}", dto.getDeviceId(), dto.getPayload());
    }
}