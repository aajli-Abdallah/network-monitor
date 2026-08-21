package com.networkmonitor.controller;

import com.networkmonitor.dto.ScanSessionDto;
import com.networkmonitor.service.DeviceService;
import com.networkmonitor.service.NetworkScannerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/api/scans")
@RequiredArgsConstructor
@Tag(name = "Scans", description = "Trigger network scans and view scan history")
public class ScanController {

    private final NetworkScannerService networkScannerService;
    private final DeviceService deviceService;

    @PostMapping("/trigger")
    @Operation(summary = "Trigger a manual network scan")
    public ResponseEntity<?> triggerScan() {
        if (networkScannerService.isScanRunning()) {
            return ResponseEntity.accepted()
                    .body(Map.of("message", "A scan is already in progress"));
        }
        // Run scan in a virtual thread to return immediately
        Thread.ofVirtual().name("manual-scan").start(networkScannerService::runScan);
        return ResponseEntity.accepted()
                .body(Map.of("message", "Scan started. Check /api/scans/latest for results."));
    }

    @GetMapping
    @Operation(summary = "List scan history (paginated, newest first)")
    public Page<ScanSessionDto> getScanHistory(
            @PageableDefault(size = 20) Pageable pageable) {
        return deviceService.getScanHistory(pageable);
    }

    @GetMapping("/latest")
    @Operation(summary = "Get the most recent scan session")
    public ResponseEntity<ScanSessionDto> getLatestScan() {
        ScanSessionDto latest = deviceService.getLatestScan();
        return latest != null ? ResponseEntity.ok(latest) : ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a specific scan session by ID")
    public ResponseEntity<ScanSessionDto> getScan(@PathVariable UUID id) {
        try {
            return ResponseEntity.ok(deviceService.getScanById(id));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/status")
    @Operation(summary = "Check if a scan is currently running")
    public Map<String, Object> getScanStatus() {
        return Map.of(
                "scanning", networkScannerService.isScanRunning(),
                "message", networkScannerService.isScanRunning()
                        ? "Scan in progress..." : "No scan running"
        );
    }
}
