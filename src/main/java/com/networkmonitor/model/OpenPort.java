package com.networkmonitor.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "open_ports", indexes = {
        @Index(name = "idx_open_port_device", columnList = "device_id"),
        @Index(name = "idx_open_port_session", columnList = "scan_session_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OpenPort {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "port_number", nullable = false)
    private Integer portNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "protocol", nullable = false, length = 10)
    @Builder.Default
    private Protocol protocol = Protocol.TCP;

    @Column(name = "service_name", length = 100)
    private String serviceName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "device_id", nullable = false)
    private Device device;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "scan_session_id")
    private ScanSession scanSession;

    public enum Protocol {
        TCP, UDP
    }
}
