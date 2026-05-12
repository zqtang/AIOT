package com.aiot.ai.dto;

import lombok.Data;

import java.util.List;

@Data
public class AnomalyDetectionDTO {

    private Long deviceId;

    private String metricName;

    private List<Double> values;

    private String detectionMethod;

    private Double threshold;

    private Integer windowSize;
}