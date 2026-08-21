package com.networkmonitor.service;

import com.networkmonitor.model.Device;
import com.networkmonitor.model.OpenPort;
import com.networkmonitor.model.ScanSession;
import com.networkmonitor.repository.DeviceRepository;
import com.networkmonitor.repository.OpenPortRepository;
import com.networkmonitor.repository.ScanSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Orchestrates network scans: detects the local subnet, pings hosts,
 * reads MAC addresses from the ARP table, scans ports, and persists results.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class NetworkScannerService {

    private final ArpScannerService arpScannerService;
    private final PortScannerService portScannerService;
    private final DeviceRepository deviceRepository;
    private final ScanSessionRepository scanSessionRepository;
    private final OpenPortRepository openPortRepository;

    private volatile boolean scanRunning = false;

    /**
     * Scheduled scan — runs every 5 minutes by default.
     * Cron expression is configurable via application.yml.
     */
    @Scheduled(cron = "${scanner.cron:0 */5 * * * *}")
    public void scheduledScan() {
        log.info("Scheduled network scan starting...");
        runScan();
    }

    /**
     * Triggers a manual scan and returns the completed ScanSession.
     */
    @Transactional
    public ScanSession triggerManualScan() {
        if (scanRunning) {
            log.warn("A scan is already running, skipping manual trigger");
            // Return the latest RUNNING session
            return scanSessionRepository
                    .findByStatusOrderByStartedAtDesc(ScanSession.ScanStatus.RUNNING)
                    .stream().findFirst()
                    .orElseThrow(() -> new IllegalStateException("Scan is running but no session found"));
        }
        return runScan();
    }

    /**
     * Core scan logic.
     */
    @Transactional
    public ScanSession runScan() {
        if (scanRunning) {
            log.warn("Scan already in progress — skipping");
            return null;
        }
        scanRunning = true;

        String subnet = arpScannerService.detectSubnet();
        ScanSession session = ScanSession.builder()
                .subnet(subnet + ".0/24")
                .status(ScanSession.ScanStatus.RUNNING)
                .build();
        session = scanSessionRepository.save(session);

        try {
            log.info("Starting scan of {}.0/24", subnet);

            // Step 1: ARP scan to get IP → MAC mapping
            Map<String, String> arpResults = arpScannerService.scanSubnet(subnet);

            int devicesFound = 0;
            int devicesOnline = 0;
            int totalPortsFound = 0;
            List<OpenPort> portsToSave = new ArrayList<>();

            // Step 2: Process each discovered device
            for (Map.Entry<String, String> entry : arpResults.entrySet()) {
                String ip = entry.getKey();
                String mac = entry.getValue();

                // Ping to check if alive and measure latency
                long responseTime = arpScannerService.ping(ip);
                boolean isOnline = responseTime >= 0;

                // Resolve hostname
                String hostname = arpScannerService.resolveHostname(ip);

                // Vendor lookup
                String vendor = arpScannerService.lookupVendor(mac);

                // Find or create device record
                Device device = findOrCreateDevice(ip, mac);
                device.setMacAddress(mac);
                device.setHostname(hostname);
                device.setVendor(vendor);
                device.setStatus(isOnline ? Device.DeviceStatus.ONLINE : Device.DeviceStatus.OFFLINE);
                device.setResponseTimeMs(isOnline ? responseTime : null);
                device = deviceRepository.save(device);

                devicesFound++;
                if (isOnline) devicesOnline++;

                // Step 3: Port scan (only for online devices)
                if (isOnline) {
                    openPortRepository.deleteByDeviceId(device.getId());
                    List<Integer> openPorts = portScannerService.scanPorts(ip);
                    for (int port : openPorts) {
                        OpenPort op = OpenPort.builder()
                                .portNumber(port)
                                .protocol(OpenPort.Protocol.TCP)
                                .serviceName(portScannerService.getServiceName(port))
                                .device(device)
                                .scanSession(session)
                                .build();
                        portsToSave.add(op);
                    }
                    totalPortsFound += openPorts.size();
                }
            }

            // Mark previously-seen devices as OFFLINE if not found in this scan
            markMissingDevicesOffline(arpResults, subnet);

            // Batch save ports
            if (!portsToSave.isEmpty()) {
                openPortRepository.saveAll(portsToSave);
            }

            // Update session as completed
            session.setStatus(ScanSession.ScanStatus.COMPLETED);
            session.setCompletedAt(LocalDateTime.now());
            session.setDevicesFound(devicesFound);
            session.setDevicesOnline(devicesOnline);
            session.setPortsScanned(totalPortsFound);
            session = scanSessionRepository.save(session);

            log.info("Scan complete: {} devices found, {} online, {} open ports",
                    devicesFound, devicesOnline, totalPortsFound);

        } catch (Exception e) {
            log.error("Scan failed with error: {}", e.getMessage(), e);
            session.setStatus(ScanSession.ScanStatus.FAILED);
            session.setCompletedAt(LocalDateTime.now());
            session.setErrorMessage(e.getMessage());
            session = scanSessionRepository.save(session);
        } finally {
            scanRunning = false;
        }

        return session;
    }

    private Device findOrCreateDevice(String ip, String mac) {
        // Try to find by MAC first (stable identifier), then IP
        if (mac != null) {
            Optional<Device> byMac = deviceRepository.findByMacAddress(mac);
            if (byMac.isPresent()) return byMac.get();
        }
        return deviceRepository.findByIpAddress(ip)
                .orElseGet(() -> Device.builder().ipAddress(ip).build());
    }

    private void markMissingDevicesOffline(Map<String, String> foundDevices, String subnet) {
        String subnetPrefix = subnet + ".";
        List<Device> allDevices = deviceRepository.findAll();
        for (Device device : allDevices) {
            if (device.getIpAddress().startsWith(subnetPrefix)
                    && !foundDevices.containsKey(device.getIpAddress())
                    && device.getStatus() == Device.DeviceStatus.ONLINE) {
                device.setStatus(Device.DeviceStatus.OFFLINE);
                deviceRepository.save(device);
            }
        }
    }

    public boolean isScanRunning() {
        return scanRunning;
    }
}
