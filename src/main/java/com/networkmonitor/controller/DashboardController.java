package com.networkmonitor.controller;

import com.networkmonitor.dto.DashboardStatsDto;
import com.networkmonitor.service.DeviceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Aggregated statistics for the web dashboard")
public class DashboardController {

    private final DeviceService deviceService;

    @GetMapping("/stats")
    @Operation(summary = "Get dashboard summary statistics")
    public DashboardStatsDto getStats() {
        return deviceService.getDashboardStats();
    }
}
