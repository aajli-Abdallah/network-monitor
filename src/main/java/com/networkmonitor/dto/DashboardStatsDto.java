package com.networkmonitor.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDto {

    private long totalDevices;
    private long onlineDevices;
    private long offlineDevices;
    private long unknownDevices;
    private long scansToday;
    private ScanSessionDto latestScan;
}
