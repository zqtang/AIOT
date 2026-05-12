package com.aiot.ai.service;

import com.aiot.ai.dto.TrendAnalysisDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrendAnalysisService {

    private final Random random = new Random();

    public TrendAnalysisDTO analyzeTrend(Long deviceId, String metricName, 
                                         LocalDateTime startTime, LocalDateTime endTime,
                                         String aggregationType) {
        TrendAnalysisDTO analysis = new TrendAnalysisDTO();
        analysis.setDeviceId(deviceId);
        analysis.setMetricName(metricName);
        analysis.setStartTime(startTime);
        analysis.setEndTime(endTime);
        analysis.setAggregationType(aggregationType);

        List<TrendAnalysisDTO.DataPoint> dataPoints = generateMockDataPoints(startTime, endTime);
        analysis.setDataPoints(dataPoints);

        TrendAnalysisDTO.TrendInfo trendInfo = calculateTrend(dataPoints);
        analysis.setTrendInfo(trendInfo);

        log.info("趋势分析完成: 设备ID={}, 指标={}, 趋势方向={}", deviceId, metricName, trendInfo.getTrendDirection());
        return analysis;
    }

    private List<TrendAnalysisDTO.DataPoint> generateMockDataPoints(LocalDateTime startTime, LocalDateTime endTime) {
        List<TrendAnalysisDTO.DataPoint> points = new ArrayList<>();
        LocalDateTime current = startTime;
        
        double baseValue = 50.0;
        double trend = random.nextDouble() * 0.1 - 0.05;

        while (!current.isAfter(endTime)) {
            double value = baseValue + random.nextDouble() * 10 - 5;
            TrendAnalysisDTO.DataPoint point = new TrendAnalysisDTO.DataPoint();
            point.setTime(current);
            point.setValue(Math.round(value * 100.0) / 100.0);
            points.add(point);

            baseValue += trend;
            current = current.plusHours(1);
        }

        return points;
    }

    private TrendAnalysisDTO.TrendInfo calculateTrend(List<TrendAnalysisDTO.DataPoint> points) {
        TrendAnalysisDTO.TrendInfo info = new TrendAnalysisDTO.TrendInfo();

        if (points == null || points.size() < 2) {
            info.setTrendDirection("STABLE");
            info.setSlope(0.0);
            info.setForecastValue(0.0);
            info.setConfidenceInterval(0.0);
            return info;
        }

        int n = points.size();
        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;

        for (int i = 0; i < n; i++) {
            double x = i;
            double y = points.get(i).getValue();
            sumX += x;
            sumY += y;
            sumXY += x * y;
            sumX2 += x * x;
        }

        double slope = (n * sumXY - sumX * sumY) / (n * sumX2 - sumX * sumX);
        info.setSlope(Math.round(slope * 1000.0) / 1000.0);

        if (Math.abs(slope) < 0.01) {
            info.setTrendDirection("STABLE");
        } else if (slope > 0) {
            info.setTrendDirection("UPWARD");
        } else {
            info.setTrendDirection("DOWNWARD");
        }

        double lastValue = points.get(n - 1).getValue();
        double forecast = lastValue + slope * 24;
        info.setForecastValue(Math.round(forecast * 100.0) / 100.0);

        double variance = 0;
        double meanY = sumY / n;
        for (TrendAnalysisDTO.DataPoint point : points) {
            variance += Math.pow(point.getValue() - meanY, 2);
        }
        variance /= n;
        double stdDev = Math.sqrt(variance);
        info.setConfidenceInterval(Math.round(stdDev * 100.0) / 100.0);

        return info;
    }
}