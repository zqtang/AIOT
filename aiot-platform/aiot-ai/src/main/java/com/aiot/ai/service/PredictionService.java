package com.aiot.ai.service;

import com.aiot.ai.dto.PredictionRequestDTO;
import com.aiot.ai.entity.PredictionModel;
import com.aiot.ai.entity.PredictionResult;
import com.aiot.ai.repository.PredictionModelRepository;
import com.aiot.ai.repository.PredictionResultRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Slf4j
@Service
@RequiredArgsConstructor
public class PredictionService {

    private final PredictionModelRepository modelRepository;
    private final PredictionResultRepository resultRepository;
    private final Random random = new Random();

    public PredictionModel createModel(PredictionModel model) {
        model.setCreatedTime(LocalDateTime.now());
        model.setUpdatedTime(LocalDateTime.now());
        if (model.getStatus() == null) {
            model.setStatus("ACTIVE");
        }
        return modelRepository.save(model);
    }

    public PredictionModel updateModel(Long id, PredictionModel model) {
        return modelRepository.findById(id)
                .map(existing -> {
                    existing.setModelName(model.getModelName());
                    existing.setModelType(model.getModelType());
                    existing.setDescription(model.getDescription());
                    existing.setModelPath(model.getModelPath());
                    existing.setStatus(model.getStatus());
                    existing.setAccuracy(model.getAccuracy());
                    existing.setUpdatedTime(LocalDateTime.now());
                    return modelRepository.save(existing);
                })
                .orElse(null);
    }

    public Page<PredictionModel> getModels(Long tenantId, String status, String modelType, Pageable pageable) {
        if (status != null && !status.isEmpty()) {
            return modelRepository.findByStatus(status, pageable);
        }
        if (modelType != null && !modelType.isEmpty()) {
            return modelRepository.findByModelType(modelType, pageable);
        }
        return modelRepository.findByTenantId(tenantId, pageable);
    }

    public PredictionModel getModelById(Long id) {
        return modelRepository.findById(id).orElse(null);
    }

    public void deleteModel(Long id) {
        modelRepository.deleteById(id);
    }

    public PredictionResult predict(PredictionRequestDTO request) {
        PredictionModel model = modelRepository.findById(request.getModelId()).orElse(null);
        if (model == null) {
            throw new IllegalArgumentException("预测模型不存在: " + request.getModelId());
        }

        PredictionResult result = new PredictionResult();
        result.setModelId(request.getModelId());
        result.setDeviceId(request.getDeviceId());
        result.setPredictedMetric(request.getPredictedMetric());
        result.setPredictedTime(request.getPredictTime() != null ? request.getPredictTime() : LocalDateTime.now());
        result.setCreatedTime(LocalDateTime.now());
        result.setTenantId(1L);

        double baseValue = request.getInputFeatures() != null && request.getInputFeatures().containsKey("currentValue")
                ? request.getInputFeatures().get("currentValue")
                : 100.0;

        double prediction = baseValue * (0.95 + random.nextDouble() * 0.1);
        result.setPredictedValue(Math.round(prediction * 100.0) / 100.0);
        
        double confidence = 0.75 + random.nextDouble() * 0.24;
        result.setConfidence(Math.round(confidence * 100.0) / 100.0);

        double deviation = Math.abs(prediction - baseValue) / baseValue;
        if (deviation > 0.15) {
            result.setRiskLevel("HIGH");
            result.setRecommendation("建议立即检查设备状态，可能存在潜在故障风险。");
        } else if (deviation > 0.08) {
            result.setRiskLevel("MEDIUM");
            result.setRecommendation("建议密切关注设备运行状态，安排定期检查。");
        } else {
            result.setRiskLevel("LOW");
            result.setRecommendation("设备运行状态正常，继续监控即可。");
        }

        resultRepository.save(result);
        log.info("预测完成: 设备ID={}, 指标={}, 预测值={}, 风险等级={}", 
                request.getDeviceId(), request.getPredictedMetric(), result.getPredictedValue(), result.getRiskLevel());

        return result;
    }

    public Page<PredictionResult> getResults(Long tenantId, Long deviceId, String riskLevel, Pageable pageable) {
        if (deviceId != null) {
            return resultRepository.findByDeviceId(deviceId, pageable);
        }
        if (riskLevel != null && !riskLevel.isEmpty()) {
            return resultRepository.findByRiskLevel(riskLevel, pageable);
        }
        return resultRepository.findByTenantId(tenantId, pageable);
    }

    public PredictionResult getResultById(Long id) {
        return resultRepository.findById(id).orElse(null);
    }

    public List<PredictionResult> getRecentResultsByDevice(Long deviceId) {
        return resultRepository.findByDeviceIdOrderByPredictedTimeDesc(deviceId);
    }
}