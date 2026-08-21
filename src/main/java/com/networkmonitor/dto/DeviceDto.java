package com.networkmonitor.dto;

import com.networkmonitor.model.Device;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceDto {

    private UUID id;
    private String ipAddress;
    private String macAddress;
    private String hostname;
    private String vendor;
    private String alias;
    private String notes;
    private Device.DeviceStatus status;
    private Long responseTimeMs;
    private LocalDateTime firstSeen;
    private LocalDateTime lastSeen;
    private List<OpenPortDto> openPorts;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OpenPortDto {
        private UUID id;
        private Integer portNumber;
        private String protocol;
        private String serviceName;
    }
}
