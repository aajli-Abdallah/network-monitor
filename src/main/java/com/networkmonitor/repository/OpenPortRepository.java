package com.networkmonitor.repository;

import com.networkmonitor.model.OpenPort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OpenPortRepository extends JpaRepository<OpenPort, UUID> {

    List<OpenPort> findByDeviceId(UUID deviceId);

    List<OpenPort> findByScanSessionId(UUID scanSessionId);

    @Modifying
    @Query("DELETE FROM OpenPort op WHERE op.device.id = :deviceId")
    void deleteByDeviceId(UUID deviceId);
}
