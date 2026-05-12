package com.aiot.ai.entity;

import lombok.Data;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "ai_anomaly_record")
public class AnomalyRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "device_id", nullable = false)
    private Long deviceId;

    @Column(name = "device_name")
    private String deviceName;

    @Column(name = "metric_name", nullable = false)
    private String metricName;

    @Column(name = "anomaly_type", nullable = false)
    private String anomalyType;

    @Column(name = "detected_value")
    private Double detectedValue;

    @Column(name = "normal_range")
    private String normalRange;

    @Column(name = "confidence")
    private Double confidence;

    @Column(name = "severity")
    private String severity;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "detected_time", nullable = false)
    private LocalDateTime detectedTime;

    @Column(name = "status")
    private String status;

    @Column(name = "tenant_id")
    private Long tenantId;
}