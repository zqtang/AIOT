package com.aiot.ai.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class TrendAnalysisDTO {

    private Long deviceId;

    private String metricName;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private String aggregationType;

    private List<DataPoint> dataPoints;

    private TrendInfo trendInfo;

    @Data
    public static class DataPoint {
        private LocalDateTime time;
        private Double value;
    }

    @Data
    public static class TrendInfo {
        private String trendDirection;
        private Double slope;
        private Double forecastValue;
        private Double confidenceInterval;
    }
}