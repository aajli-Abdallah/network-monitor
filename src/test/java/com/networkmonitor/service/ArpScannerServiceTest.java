package com.networkmonitor.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class ArpScannerServiceTest {

    @Autowired
    private ArpScannerService arpScannerService;

    @Test
    void detectSubnet_returnsNonEmptySubnet() {
        String subnet = arpScannerService.detectSubnet();
        assertThat(subnet).isNotBlank();
        // Should be in format X.X.X
        assertThat(subnet.split("\\.")).hasSize(3);
    }

    @Test
    void readArpTable_returnsMapWithValidIps() {
        Map<String, String> arpTable = arpScannerService.readArpTable();
        // ARP table may be empty in CI, but should not throw
        assertThat(arpTable).isNotNull();
        for (String ip : arpTable.keySet()) {
            assertThat(ip).matches("\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}");
        }
    }

    @Test
    void ping_localhost_isReachable() {
        long responseTime = arpScannerService.ping("127.0.0.1");
        // Localhost should always be reachable
        assertThat(responseTime).isGreaterThanOrEqualTo(0);
    }

    @Test
    void resolveHostname_localhost() {
        // Localhost should resolve to some hostname or be null
        String hostname = arpScannerService.resolveHostname("127.0.0.1");
        // Just assert it doesn't throw
        assertThat(hostname == null || !hostname.isEmpty()).isTrue();
    }

    @Test
    void lookupVendor_raspberry_pi_mac_returnsCorrectVendor() {
        String vendor = arpScannerService.lookupVendor("b8:27:eb:00:00:00");
        assertThat(vendor).isEqualTo("Raspberry Pi");
    }

    @Test
    void lookupVendor_unknown_mac_returnsUnknown() {
        String vendor = arpScannerService.lookupVendor("99:99:99:00:00:00");
        assertThat(vendor).isEqualTo("Unknown");
    }

    @Test
    void lookupVendor_null_returnsUnknown() {
        assertThat(arpScannerService.lookupVendor(null)).isEqualTo("Unknown");
    }
}
