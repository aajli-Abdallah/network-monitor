package com.networkmonitor.service;

import com.networkmonitor.dto.DashboardStatsDto;
import com.networkmonitor.dto.DeviceDto;
import com.networkmonitor.dto.ScanSessionDto;
import com.networkmonitor.model.Device;
import com.networkmonitor.model.ScanSession;
import com.networkmonitor.repository.DeviceRepository;
import com.networkmonitor.repository.ScanSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

/**
 * Business logic for device management and dashboard stats.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final ScanSessionRepository scanSessionRepository;

    @Transactional(readOnly = true)
    public Page<DeviceDto> getAllDevices(Pageable pageable) {
        return deviceRepository.findAll(pageable).map(this::toDto);
    }

    @Transactional(readOnly = true)
    public DeviceDto getDeviceById(UUID id) {
        Device device = deviceRepository.findByIdWithPorts(id)
                .orElseThrow(() -> new NoSuchElementException("Device not found: " + id));
        return toDto(device);
    }

    @Transactional(readOnly = true)
    public List<DeviceDto> getOnlineDevices() {
        return deviceRepository.findByStatus(Device.DeviceStatus.ONLINE)
                .stream().map(this::toDto).toList();
    }

    @Transactional
    public DeviceDto updateDevice(UUID id, String alias, String notes) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Device not found: " + id));
        if (alias != null) device.setAlias(alias);
        if (notes != null) device.setNotes(notes);
        return toDto(deviceRepository.save(device));
    }

    @Transactional
    public void deleteDevice(UUID id) {
        if (!deviceRepository.existsById(id)) {
            throw new NoSuchElementException("Device not found: " + id);
        }
        deviceRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public DashboardStatsDto getDashboardStats() {
        long total = deviceRepository.count();
        long online = deviceRepository.countByStatus(Device.DeviceStatus.ONLINE);
        long offline = deviceRepository.countByStatus(Device.DeviceStatus.OFFLINE);
        long unknown = deviceRepository.countByStatus(Device.DeviceStatus.UNKNOWN);

        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        long scansToday = scanSessionRepository.countSince(todayStart);

        ScanSessionDto latestScan = scanSessionRepository
                .findTopByOrderByStartedAtDesc()
                .map(this::toSessionDto)
                .orElse(null);

        return DashboardStatsDto.builder()
                .totalDevices(total)
                .onlineDevices(online)
                .offlineDevices(offline)
                .unknownDevices(unknown)
                .scansToday(scansToday)
                .latestScan(latestScan)
                .build();
    }

    @Transactional(readOnly = true)
    public Page<ScanSessionDto> getScanHistory(Pageable pageable) {
        return scanSessionRepository.findAllByOrderByStartedAtDesc(pageable)
                .map(this::toSessionDto);
    }

    @Transactional(readOnly = true)
    public ScanSessionDto getLatestScan() {
        return scanSessionRepository.findTopByOrderByStartedAtDesc()
                .map(this::toSessionDto)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public ScanSessionDto getScanById(UUID id) {
        ScanSession session = scanSessionRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Scan session not found: " + id));
        return toSessionDto(session);
    }

    // ── Mappers ──────────────────────────────────────────────────────────────

    public DeviceDto toDto(Device device) {
        List<DeviceDto.OpenPortDto> ports = device.getOpenPorts() == null ? List.of() :
                device.getOpenPorts().stream()
                        .map(op -> DeviceDto.OpenPortDto.builder()
                                .id(op.getId())
                                .portNumber(op.getPortNumber())
                                .protocol(op.getProtocol().name())
                                .serviceName(op.getServiceName())
                                .build())
                        .toList();

        return DeviceDto.builder()
                .id(device.getId())
                .ipAddress(device.getIpAddress())
                .macAddress(device.getMacAddress())
                .hostname(device.getHostname())
                .vendor(device.getVendor())
                .alias(device.getAlias())
                .notes(device.getNotes())
                .status(device.getStatus())
                .responseTimeMs(device.getResponseTimeMs())
                .firstSeen(device.getFirstSeen())
                .lastSeen(device.getLastSeen())
                .openPorts(ports)
                .build();
    }

    public ScanSessionDto toSessionDto(ScanSession session) {
        return ScanSessionDto.builder()
                .id(session.getId())
                .startedAt(session.getStartedAt())
                .completedAt(session.getCompletedAt())
                .subnet(session.getSubnet())
                .devicesFound(session.getDevicesFound())
                .devicesOnline(session.getDevicesOnline())
                .portsScanned(session.getPortsScanned())
                .status(session.getStatus())
                .errorMessage(session.getErrorMessage())
                .durationSeconds(session.getDurationSeconds())
                .build();
    }
}
