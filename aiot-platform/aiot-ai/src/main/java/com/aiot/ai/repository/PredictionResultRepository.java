package com.aiot.ai.repository;

import com.aiot.ai.entity.PredictionResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PredictionResultRepository extends JpaRepository<PredictionResult, Long> {

    Page<PredictionResult> findByTenantId(Long tenantId, Pageable pageable);

    Page<PredictionResult> findByDeviceId(Long deviceId, Pageable pageable);

    Page<PredictionResult> findByModelId(Long modelId, Pageable pageable);

    Page<PredictionResult> findByRiskLevel(String riskLevel, Pageable pageable);

    List<PredictionResult> findByDeviceIdOrderByPredictedTimeDesc(Long deviceId);

    List<PredictionResult> findByModelIdAndPredictedTimeBetween(Long modelId, LocalDateTime start, LocalDateTime end);
}