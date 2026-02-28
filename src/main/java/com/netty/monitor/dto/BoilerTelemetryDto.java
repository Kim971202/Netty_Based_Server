package com.netty.monitor.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BoilerTelemetryDto {
    private String deviceId;
    private String payload; // This holds the decoded text where we look for keywords
}