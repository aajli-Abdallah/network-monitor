package com.networkmonitor.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Discovers devices on the local network by combining ICMP ping sweeps
 * with ARP table lookups. Works on Linux/macOS (including WSL2/Docker host
 * networking) and degrades gracefully on Windows where some commands differ.
 */
@Service
@Slf4j
public class ArpScannerService {

    // Matches IPv4 addresses
    private static final Pattern IP_PATTERN =
            Pattern.compile("(\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3})");
    // Matches MAC addresses in XX:XX:XX:XX:XX:XX or XX-XX-XX-XX-XX-XX format
    private static final Pattern MAC_PATTERN =
            Pattern.compile("([0-9a-fA-F]{2}[:\\-]){5}[0-9a-fA-F]{2}");

    private static final int PING_TIMEOUT_MS = 1000;

    /**
     * Detects the local network subnet (e.g., "192.168.1").
     */
    public String detectSubnet() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface iface = interfaces.nextElement();
                if (iface.isLoopback() || !iface.isUp()) continue;

                Enumeration<InetAddress> addresses = iface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    String ip = addr.getHostAddress();
                    // Only IPv4, skip loopback and link-local
                    if (ip.contains(":") || ip.startsWith("127.") || ip.startsWith("169.254.")) continue;
                    // Return the first three octets (subnet)
                    String[] parts = ip.split("\\.");
                    if (parts.length == 4) {
                        return parts[0] + "." + parts[1] + "." + parts[2];
                    }
                }
            }
        } catch (SocketException e) {
            log.warn("Could not enumerate network interfaces: {}", e.getMessage());
        }
        return "192.168.1"; // fallback
    }

    /**
     * Pings all hosts in the /24 subnet to populate the ARP table,
     * then reads the ARP table to collect IP→MAC mappings.
     *
     * @param subnet e.g. "192.168.1"
     * @return map of IP → MAC (MAC may be null if not resolved)
     */
    public Map<String, String> scanSubnet(String subnet) {
        log.info("Scanning subnet {}.0/24 ...", subnet);
        Map<String, String> result = new LinkedHashMap<>();

        // Step 1: Parallel ping sweep to warm up the ARP table
        pingSweep(subnet);

        // Step 2: Read ARP table
        Map<String, String> arpTable = readArpTable();

        // Step 3: Combine: any host that replied to ping OR is in ARP table
        for (Map.Entry<String, String> entry : arpTable.entrySet()) {
            result.put(entry.getKey(), entry.getValue());
        }

        log.info("Found {} entries in ARP table for {}.0/24", result.size(), subnet);
        return result;
    }

    /**
     * Sends ICMP pings to every host in the /24 to warm the ARP cache.
     * Uses virtual threads (Java 21) for concurrency.
     */
    private void pingSweep(String subnet) {
        List<Thread> threads = new ArrayList<>();
        for (int i = 1; i <= 254; i++) {
            final String ip = subnet + "." + i;
            Thread t = Thread.ofVirtual().start(() -> {
                try {
                    InetAddress.getByName(ip).isReachable(PING_TIMEOUT_MS);
                } catch (IOException e) {
                    // ignore unreachable hosts
                }
            });
            threads.add(t);
        }
        // Wait for all pings to complete
        for (Thread t : threads) {
            try {
                t.join(PING_TIMEOUT_MS + 500L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Reads the OS ARP table and returns a map of IP → MAC address.
     * Supports both Linux (`arp -n`) and Windows (`arp -a`) output formats.
     */
    public Map<String, String> readArpTable() {
        Map<String, String> arpTable = new LinkedHashMap<>();
        boolean isWindows = System.getProperty("os.name", "").toLowerCase().contains("windows");
        String command = isWindows ? "arp -a" : "arp -n";

        try {
            Process process = Runtime.getRuntime().exec(command);
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    Matcher ipMatcher = IP_PATTERN.matcher(line);
                    Matcher macMatcher = MAC_PATTERN.matcher(line);
                    if (ipMatcher.find() && macMatcher.find()) {
                        String ip = ipMatcher.group();
                        String mac = macMatcher.group().replace("-", ":").toLowerCase();
                        // Skip broadcast/multicast MACs
                        if (!mac.equals("ff:ff:ff:ff:ff:ff") && !ip.endsWith(".255")) {
                            arpTable.put(ip, mac);
                        }
                    }
                }
            }
            process.waitFor();
        } catch (IOException | InterruptedException e) {
            log.warn("Could not read ARP table: {}", e.getMessage());
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
        }
        return arpTable;
    }

    /**
     * Checks if a specific host is reachable and returns response time in ms.
     *
     * @return response time in ms, or -1 if unreachable
     */
    public long ping(String ip) {
        try {
            long start = System.currentTimeMillis();
            boolean reachable = InetAddress.getByName(ip).isReachable(PING_TIMEOUT_MS);
            return reachable ? System.currentTimeMillis() - start : -1L;
        } catch (IOException e) {
            return -1L;
        }
    }

    /**
     * Resolves the hostname for a given IP address.
     */
    public String resolveHostname(String ip) {
        try {
            InetAddress addr = InetAddress.getByName(ip);
            String hostname = addr.getCanonicalHostName();
            // If hostname == IP, it wasn't resolved
            return hostname.equals(ip) ? null : hostname;
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * Looks up the vendor name from the MAC OUI prefix using a built-in table.
     * A full OUI database lookup would require an external file; this covers common vendors.
     */
    public String lookupVendor(String mac) {
        if (mac == null || mac.length() < 8) return "Unknown";
        String oui = mac.substring(0, 8).toUpperCase();
        return VENDOR_MAP.getOrDefault(oui, "Unknown");
    }

    // Common OUI → Vendor mapping (subset of the IEEE OUI database)
    private static final Map<String, String> VENDOR_MAP = Map.ofEntries(
            Map.entry("00:50:56", "VMware"),
            Map.entry("00:0C:29", "VMware"),
            Map.entry("00:1A:11", "Google"),
            Map.entry("00:17:88", "Philips Hue"),
            Map.entry("B8:27:EB", "Raspberry Pi"),
            Map.entry("DC:A6:32", "Raspberry Pi"),
            Map.entry("E4:5F:01", "Raspberry Pi"),
            Map.entry("3C:22:FB", "Apple"),
            Map.entry("A4:C3:F0", "Apple"),
            Map.entry("78:4F:43", "Apple"),
            Map.entry("00:1B:44", "SanDisk"),
            Map.entry("00:23:AE", "Cisco"),
            Map.entry("00:1A:A1", "Cisco"),
            Map.entry("FC:EC:DA", "Ubiquiti"),
            Map.entry("04:18:D6", "Ubiquiti"),
            Map.entry("18:E8:29", "TP-Link"),
            Map.entry("50:3E:AA", "TP-Link"),
            Map.entry("74:DA:38", "Edimax"),
            Map.entry("00:E0:4C", "Realtek"),
            Map.entry("08:00:27", "VirtualBox"),
            Map.entry("52:54:00", "QEMU/KVM"),
            Map.entry("00:15:5D", "Microsoft Hyper-V"),
            Map.entry("00:03:FF", "Microsoft"),
            Map.entry("28:C6:3F", "Amazon"),
            Map.entry("FC:65:DE", "Amazon Echo"),
            Map.entry("AC:63:BE", "Samsung"),
            Map.entry("70:F9:27", "Samsung"),
            Map.entry("00:25:D3", "Sony"),
            Map.entry("D0:37:45", "TP-Link"),
            Map.entry("C8:3A:35", "Tenda")
    );
}
