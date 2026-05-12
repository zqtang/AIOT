package com.aiot.edge.entity;

import lombok.Data;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "edge_data_cache")
public class EdgeDataCache {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "node_id", nullable = false)
    private Long nodeId;

    @Column(name = "device_id", nullable = false)
    private Long deviceId;

    @Column(name = "data_type")
    private String dataType;

    @Column(name = "data_content", columnDefinition = "TEXT")
    private String dataContent;

    @Column(name = "data_time", nullable = false)
    private LocalDateTime dataTime;

    @Column(name = "upload_status")
    private String uploadStatus;

    @Column(name = "upload_time")
    private LocalDateTime uploadTime;

    @Column(name = "retry_count")
    private Integer retryCount;

    @Column(name = "tenant_id")
    private Long tenantId;
}