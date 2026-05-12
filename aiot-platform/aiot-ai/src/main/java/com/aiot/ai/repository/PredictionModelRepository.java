package com.aiot.ai.repository;

import com.aiot.ai.entity.PredictionModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PredictionModelRepository extends JpaRepository<PredictionModel, Long> {

    Page<PredictionModel> findByTenantId(Long tenantId, Pageable pageable);

    Page<PredictionModel> findByStatus(String status, Pageable pageable);

    Page<PredictionModel> findByModelType(String modelType, Pageable pageable);

    List<PredictionModel> findByStatusOrderByCreatedTimeDesc(String status);

    PredictionModel findByModelName(String modelName);
}