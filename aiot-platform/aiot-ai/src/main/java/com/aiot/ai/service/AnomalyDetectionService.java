package com.aiot.ai.service;

import com.aiot.ai.dto.AnomalyDetectionDTO;
import com.aiot.ai.entity.AnomalyRecord;
import com.aiot.ai.repository.AnomalyRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnomalyDetectionService {

    private final AnomalyRecordRepository anomalyRecordRepository;

    public AnomalyRecord detectAnomaly(AnomalyDetectionDTO dto) {
        AnomalyRecord record = null;

        if ("STATISTICAL".equalsIgnoreCase(dto.getDetectionMethod())) {
            record = detectByStatisticalMethod(dto);
        } else if ("ML".equalsIgnoreCase(dto.getDetectionMethod())) {
            record = detectByMLMethod(dto);
        } else {
            record = detectByThreshold(dto);
        }

        if (record != null) {
            anomalyRecordRepository.save(record);
            log.info("检测到异常: 设备ID={}, 指标={}, 类型={}", 
                    dto.getDeviceId(), dto.getMetricName(), record.getAnomalyType());
        }

        return record;
    }

    private AnomalyRecord detectByThreshold(AnomalyDetectionDTO dto) {
        for (Double value : dto.getValues()) {
            if (dto.getThreshold() != null && Math.abs(value) > dto.getThreshold()) {
                return createAnomalyRecord(dto.getDeviceId(), dto.getMetricName(), value,
                        "THRESHOLD", dto.getThreshold().toString());
            }
        }
        return null;
    }

    private AnomalyRecord detectByStatisticalMethod(AnomalyDetectionDTO dto) {
        List<Double> values = dto.getValues();
        if (values == null || values.size() < 3) {
            return null;
        }

        double mean = values.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double variance = values.stream().mapToDouble(v -> Math.pow(v - mean, 2)).average().orElse(0);
        double stdDev = Math.sqrt(variance);

        double threshold = 3 * stdDev;
        String normalRange = String.format("%.2f - %.2f", mean - threshold, mean + threshold);

        for (Double value : values) {
            double zScore = Math.abs((value - mean) / stdDev);
            if (zScore > 3) {
                AnomalyRecord record = createAnomalyRecord(dto.getDeviceId(), dto.getMetricName(), value,
                        "STATISTICAL", normalRange);
                record.setConfidence(Math.min(zScore / 5, 1.0));
                record.setSeverity(zScore > 4 ? "HIGH" : zScore > 3.5 ? "MEDIUM" : "LOW");
                return record;
            }
        }
        return null;
    }

    private AnomalyRecord detectByMLMethod(AnomalyDetectionDTO dto) {
        List<Double> values = dto.getValues();
        if (values == null || values.isEmpty()) {
            return null;
        }

        double recentMean = values.stream().skip(Math.max(0, values.size() - 5)).mapToDouble(Double::doubleValue).average().orElse(0);
        double overallMean = values.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        
        double deviation = Math.abs(recentMean - overallMean) / overallMean;
        
        if (deviation > 0.2) {
            AnomalyRecord record = createAnomalyRecord(dto.getDeviceId(), dto.getMetricName(), recentMean,
                    "ML_ALGORITHM", String.format("预期值: %.2f", overallMean));
            record.setConfidence(Math.min(deviation * 3, 1.0));
            record.setSeverity(deviation > 0.4 ? "HIGH" : deviation > 0.3 ? "MEDIUM" : "LOW");
            return record;
        }
        return null;
    }

    private AnomalyRecord createAnomalyRecord(Long deviceId, String metricName, Double detectedValue,
                                               String anomalyType, String normalRange) {
        AnomalyRecord record = new AnomalyRecord();
        record.setDeviceId(deviceId);
        record.setMetricName(metricName);
        record.setDetectedValue(detectedValue);
        record.setAnomalyType(anomalyType);
        record.setNormalRange(normalRange);
        record.setDetectedTime(LocalDateTime.now());
        record.setStatus("ACTIVE");
        record.setTenantId(1L);
        record.setDescription("检测到异常值: " + detectedValue);
        return record;
    }

    public Page<AnomalyRecord> getAnomalyRecords(Long tenantId, String severity, String status, Pageable pageable) {
        if (severity != null && !severity.isEmpty()) {
            return anomalyRecordRepository.findBySeverity(severity, pageable);
        }
        if (status != null && !status.isEmpty()) {
            return anomalyRecordRepository.findByStatus(status, pageable);
        }
        return anomalyRecordRepository.findByTenantId(tenantId, pageable);
    }

    public AnomalyRecord getAnomalyRecordById(Long id) {
        return anomalyRecordRepository.findById(id).orElse(null);
    }

    public AnomalyRecord updateAnomalyStatus(Long id, String status) {
        return anomalyRecordRepository.findById(id)
                .map(record -> {
                    record.setStatus(status);
                    return anomalyRecordRepository.save(record);
                })
                .orElse(null);
    }

    public void deleteAnomalyRecord(Long id) {
        anomalyRecordRepository.deleteById(id);
    }

    public Map<String, Object> getAnomalyStatistics(Long tenantId) {
        Map<String, Object> stats = new HashMap<>();
        
        List<Object[]> severityCounts = anomalyRecordRepository.countBySeverity(tenantId);
        Map<String, Long> severityMap = new HashMap<>();
        long total = 0;
        for (Object[] row : severityCounts) {
            String severity = (String) row[0];
            Long count = (Long) row[1];
            severityMap.put(severity, count);
            total += count;
        }
        
        stats.put("total", total);
        stats.put("bySeverity", severityMap);
        
        return stats;
    }
}