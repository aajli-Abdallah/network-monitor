package com.networkmonitor.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class PortScannerServiceTest {

    @Autowired
    private PortScannerService portScannerService;

    @Test
    void getServiceName_knownPorts_returnsCorrectNames() {
        assertThat(portScannerService.getServiceName(22)).isEqualTo("SSH");
        assertThat(portScannerService.getServiceName(80)).isEqualTo("HTTP");
        assertThat(portScannerService.getServiceName(443)).isEqualTo("HTTPS");
        assertThat(portScannerService.getServiceName(5432)).isEqualTo("PostgreSQL");
        assertThat(portScannerService.getServiceName(3306)).isEqualTo("MySQL");
        assertThat(portScannerService.getServiceName(3389)).isEqualTo("RDP");
    }

    @Test
    void getServiceName_unknownPort_returnsNull() {
        assertThat(portScannerService.getServiceName(9999)).isNull();
    }

    @Test
    void scanPorts_localhost_returnsList() {
        // Scan localhost — result depends on what services are running.
        // Just verify the method returns a non-null list without throwing.
        List<Integer> ports = portScannerService.scanPorts("127.0.0.1");
        assertThat(ports).isNotNull();
        // All returned ports should be in valid range
        ports.forEach(p -> assertThat(p).isBetween(1, 65535));
        // Ports should be sorted
        for (int i = 1; i < ports.size(); i++) {
            assertThat(ports.get(i)).isGreaterThan(ports.get(i - 1));
        }
    }
}
