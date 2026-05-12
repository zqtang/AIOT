package com.aiot.ai.controller;

import com.aiot.ai.dto.TrendAnalysisDTO;
import com.aiot.ai.service.TrendAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/ai/trend")
@RequiredArgsConstructor
public class TrendAnalysisController {

    private final TrendAnalysisService trendAnalysisService;

    @GetMapping("/analyze")
    public ResponseEntity<TrendAnalysisDTO> analyzeTrend(
            @RequestParam Long deviceId,
            @RequestParam String metricName,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(defaultValue = "HOURLY") String aggregationType) {
        
        TrendAnalysisDTO analysis = trendAnalysisService.analyzeTrend(deviceId, metricName, startTime, endTime, aggregationType);
        return ResponseEntity.ok(analysis);
    }
}