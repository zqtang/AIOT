package com.aiot.ai.entity;

import lombok.Data;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "ai_prediction_model")
public class PredictionModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "model_name", nullable = false)
    private String modelName;

    @Column(name = "model_type", nullable = false)
    private String modelType;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "model_path")
    private String modelPath;

    @Column(name = "status")
    private String status;

    @Column(name = "accuracy")
    private Double accuracy;

    @Column(name = "created_time")
    private LocalDateTime createdTime;

    @Column(name = "updated_time")
    private LocalDateTime updatedTime;

    @Column(name = "tenant_id")
    private Long tenantId;
}