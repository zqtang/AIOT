package com.aiot.ai.controller;

import com.aiot.ai.dto.AnomalyDetectionDTO;
import com.aiot.ai.entity.AnomalyRecord;
import com.aiot.ai.service.AnomalyDetectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai/anomaly")
@RequiredArgsConstructor
public class AnomalyDetectionController {

    private final AnomalyDetectionService anomalyDetectionService;

    @PostMapping("/detect")
    public ResponseEntity<AnomalyRecord> detectAnomaly(@RequestBody AnomalyDetectionDTO dto) {
        AnomalyRecord record = anomalyDetectionService.detectAnomaly(dto);
        if (record != null) {
            return ResponseEntity.ok(record);
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<Page<AnomalyRecord>> getAnomalyRecords(
            @RequestParam(required = false) Long tenantId,
            @RequestParam(required = false) String severity,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "detectedTime"));
        Page<AnomalyRecord> records = anomalyDetectionService.getAnomalyRecords(tenantId, severity, status, pageable);
        return ResponseEntity.ok(records);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AnomalyRecord> getAnomalyRecordById(@PathVariable Long id) {
        AnomalyRecord record = anomalyDetectionService.getAnomalyRecordById(id);
        if (record != null) {
            return ResponseEntity.ok(record);
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<AnomalyRecord> updateAnomalyStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        AnomalyRecord record = anomalyDetectionService.updateAnomalyStatus(id, status);
        if (record != null) {
            return ResponseEntity.ok(record);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAnomalyRecord(@PathVariable Long id) {
        anomalyDetectionService.deleteAnomalyRecord(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getStatistics(@RequestParam(required = false) Long tenantId) {
        Map<String, Object> stats = anomalyDetectionService.getAnomalyStatistics(tenantId != null ? tenantId : 1L);
        return ResponseEntity.ok(stats);
    }
}