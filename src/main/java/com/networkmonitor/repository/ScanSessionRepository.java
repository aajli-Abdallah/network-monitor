package com.networkmonitor.repository;

import com.networkmonitor.model.ScanSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ScanSessionRepository extends JpaRepository<ScanSession, UUID> {

    Optional<ScanSession> findTopByOrderByStartedAtDesc();

    Page<ScanSession> findAllByOrderByStartedAtDesc(Pageable pageable);

    List<ScanSession> findByStatus(ScanSession.ScanStatus status);

    @Query("SELECT COUNT(s) FROM ScanSession s WHERE s.startedAt >= :since")
    long countSince(LocalDateTime since);

    List<ScanSession> findByStatusOrderByStartedAtDesc(ScanSession.ScanStatus status);
}
