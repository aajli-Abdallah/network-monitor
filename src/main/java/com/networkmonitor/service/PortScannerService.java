package com.networkmonitor.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

/**
 * Concurrent TCP port scanner using Java 21 virtual threads.
 * Scans a configurable range of ports on a target host.
 */
@Service
@Slf4j
public class PortScannerService {

    @Value("${scanner.port-range-start:1}")
    private int portRangeStart;

    @Value("${scanner.port-range-end:1024}")
    private int portRangeEnd;

    @Value("${scanner.port-timeout-ms:200}")
    private int portTimeoutMs;

    /**
     * Scans all ports in the configured range on the given IP address.
     *
     * @param ip target IP address
     * @return list of open port numbers
     */
    public List<Integer> scanPorts(String ip) {
        List<Integer> openPorts = new CopyOnWriteArrayList<>();
        List<Future<?>> futures = new ArrayList<>();

        // Use a virtual-thread executor for maximum I/O concurrency
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int port = portRangeStart; port <= portRangeEnd; port++) {
                final int p = port;
                futures.add(executor.submit(() -> {
                    if (isPortOpen(ip, p)) {
                        openPorts.add(p);
                    }
                }));
            }
            // Wait for all tasks
            for (Future<?> future : futures) {
                try {
                    future.get(portTimeoutMs + 100L, TimeUnit.MILLISECONDS);
                } catch (TimeoutException | ExecutionException e) {
                    // Port closed or timed out — expected
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }

        openPorts.sort(Integer::compareTo);
        log.debug("Found {} open ports on {}", openPorts.size(), ip);
        return openPorts;
    }

    /**
     * Checks whether a single TCP port is open on the given host.
     */
    private boolean isPortOpen(String ip, int port) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(ip, port), portTimeoutMs);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Returns the well-known service name for a port number, or null if unknown.
     */
    public String getServiceName(int port) {
        return SERVICE_NAMES.getOrDefault(port, null);
    }

    /**
     * Common well-known port → service name mappings.
     */
    private static final Map<Integer, String> SERVICE_NAMES = Map.ofEntries(
            Map.entry(20, "FTP Data"),
            Map.entry(21, "FTP"),
            Map.entry(22, "SSH"),
            Map.entry(23, "Telnet"),
            Map.entry(25, "SMTP"),
            Map.entry(53, "DNS"),
            Map.entry(67, "DHCP Server"),
            Map.entry(68, "DHCP Client"),
            Map.entry(69, "TFTP"),
            Map.entry(80, "HTTP"),
            Map.entry(110, "POP3"),
            Map.entry(111, "RPC"),
            Map.entry(119, "NNTP"),
            Map.entry(123, "NTP"),
            Map.entry(135, "MSRPC"),
            Map.entry(137, "NetBIOS Name"),
            Map.entry(138, "NetBIOS Datagram"),
            Map.entry(139, "NetBIOS Session"),
            Map.entry(143, "IMAP"),
            Map.entry(161, "SNMP"),
            Map.entry(162, "SNMP Trap"),
            Map.entry(179, "BGP"),
            Map.entry(194, "IRC"),
            Map.entry(389, "LDAP"),
            Map.entry(443, "HTTPS"),
            Map.entry(445, "SMB"),
            Map.entry(465, "SMTPS"),
            Map.entry(500, "IKE"),
            Map.entry(514, "Syslog"),
            Map.entry(515, "LPD"),
            Map.entry(587, "SMTP Submission"),
            Map.entry(631, "IPP"),
            Map.entry(636, "LDAPS"),
            Map.entry(993, "IMAPS"),
            Map.entry(995, "POP3S"),
            Map.entry(1080, "SOCKS"),
            Map.entry(1433, "MSSQL"),
            Map.entry(1521, "Oracle DB"),
            Map.entry(1723, "PPTP"),
            Map.entry(3306, "MySQL"),
            Map.entry(3389, "RDP"),
            Map.entry(5432, "PostgreSQL"),
            Map.entry(5900, "VNC"),
            Map.entry(6379, "Redis"),
            Map.entry(8080, "HTTP Alt"),
            Map.entry(8443, "HTTPS Alt"),
            Map.entry(8888, "Jupyter"),
            Map.entry(9200, "Elasticsearch"),
            Map.entry(27017, "MongoDB")
    );
}
