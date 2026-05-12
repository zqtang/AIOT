package com.aiot.ai.entity;

import lombok.Data;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "ai_prediction_result")
public class PredictionResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "model_id", nullable = false)
    private Long modelId;

    @Column(name = "device_id", nullable = false)
    private Long deviceId;

    @Column(name = "device_name")
    private String deviceName;

    @Column(name = "predicted_metric")
    private String predictedMetric;

    @Column(name = "predicted_value")
    private Double predictedValue;

    @Column(name = "predicted_time", nullable = false)
    private LocalDateTime predictedTime;

    @Column(name = "confidence")
    private Double confidence;

    @Column(name = "risk_level")
    private String riskLevel;

    @Column(name = "recommendation", columnDefinition = "TEXT")
    private String recommendation;

    @Column(name = "created_time")
    private LocalDateTime createdTime;

    @Column(name = "tenant_id")
    private Long tenantId;
}