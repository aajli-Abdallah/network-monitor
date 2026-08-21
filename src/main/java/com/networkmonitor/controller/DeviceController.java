package com.networkmonitor.controller;

import com.networkmonitor.dto.DeviceDto;
import com.networkmonitor.dto.DeviceUpdateRequest;
import com.networkmonitor.service.DeviceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/api/devices")
@RequiredArgsConstructor
@Tag(name = "Devices", description = "Manage discovered network devices")
public class DeviceController {

    private final DeviceService deviceService;

    @GetMapping
    @Operation(summary = "List all devices (paginated)")
    public Page<DeviceDto> getAllDevices(
            @PageableDefault(size = 50, sort = "ipAddress") Pageable pageable) {
        return deviceService.getAllDevices(pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single device with its open ports")
    public ResponseEntity<DeviceDto> getDevice(@PathVariable UUID id) {
        try {
            return ResponseEntity.ok(deviceService.getDeviceById(id));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/online")
    @Operation(summary = "List only online devices")
    public List<DeviceDto> getOnlineDevices() {
        return deviceService.getOnlineDevices();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update device alias and notes")
    public ResponseEntity<DeviceDto> updateDevice(
            @PathVariable UUID id,
            @Valid @RequestBody DeviceUpdateRequest request) {
        try {
            return ResponseEntity.ok(
                    deviceService.updateDevice(id, request.getAlias(), request.getNotes()));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove a device from the database")
    public ResponseEntity<Void> deleteDevice(@PathVariable UUID id) {
        try {
            deviceService.deleteDevice(id);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
