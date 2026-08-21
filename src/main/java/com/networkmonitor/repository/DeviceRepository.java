package com.networkmonitor.repository;

import com.networkmonitor.model.Device;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DeviceRepository extends JpaRepository<Device, UUID> {

    Optional<Device> findByIpAddress(String ipAddress);

    Optional<Device> findByMacAddress(String macAddress);

    List<Device> findByStatus(Device.DeviceStatus status);

    Page<Device> findByStatus(Device.DeviceStatus status, Pageable pageable);

    @Query("SELECT d FROM Device d LEFT JOIN FETCH d.openPorts WHERE d.id = :id")
    Optional<Device> findByIdWithPorts(UUID id);

    @Query("SELECT COUNT(d) FROM Device d WHERE d.status = :status")
    long countByStatus(Device.DeviceStatus status);

    boolean existsByIpAddress(String ipAddress);
}
