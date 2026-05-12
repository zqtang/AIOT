package com.aiot.ai.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
public class PredictionRequestDTO {

    private Long modelId;

    private Long deviceId;

    private String predictedMetric;

    private LocalDateTime predictTime;

    private Map<String, Double> inputFeatures;
}