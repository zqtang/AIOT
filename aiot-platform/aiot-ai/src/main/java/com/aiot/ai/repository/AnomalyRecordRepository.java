package com.aiot.ai.repository;

import com.aiot.ai.entity.AnomalyRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AnomalyRecordRepository extends JpaRepository<AnomalyRecord, Long> {

    Page<AnomalyRecord> findByTenantId(Long tenantId, Pageable pageable);

    Page<AnomalyRecord> findByDeviceId(Long deviceId, Pageable pageable);

    Page<AnomalyRecord> findBySeverity(String severity, Pageable pageable);

    Page<AnomalyRecord> findByStatus(String status, Pageable pageable);

    @Query("SELECT a FROM AnomalyRecord a WHERE a.detectedTime BETWEEN :startTime AND :endTime")
    Page<AnomalyRecord> findByTimeRange(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable);

    @Query("SELECT a FROM AnomalyRecord a WHERE a.tenantId = :tenantId AND a.detectedTime BETWEEN :startTime AND :endTime")
    List<AnomalyRecord> findByTenantAndTimeRange(
            @Param("tenantId") Long tenantId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    @Query("SELECT a.severity, COUNT(a) FROM AnomalyRecord a WHERE a.tenantId = :tenantId GROUP BY a.severity")
    List<Object[]> countBySeverity(@Param("tenantId") Long tenantId);
}