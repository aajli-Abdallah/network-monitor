package com.networkmonitor.dto;

import com.networkmonitor.model.ScanSession;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScanSessionDto {

    private UUID id;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private String subnet;
    private Integer devicesFound;
    private Integer devicesOnline;
    private Integer portsScanned;
    private ScanSession.ScanStatus status;
    private String errorMessage;
    private Long durationSeconds;
}
