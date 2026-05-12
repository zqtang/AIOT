package com.aiot.ai.controller;

import com.aiot.ai.dto.PredictionRequestDTO;
import com.aiot.ai.entity.PredictionModel;
import com.aiot.ai.entity.PredictionResult;
import com.aiot.ai.service.PredictionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai/prediction")
@RequiredArgsConstructor
public class PredictionController {

    private final PredictionService predictionService;

    @PostMapping("/models")
    public ResponseEntity<PredictionModel> createModel(@RequestBody PredictionModel model) {
        PredictionModel created = predictionService.createModel(model);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/models/{id}")
    public ResponseEntity<PredictionModel> updateModel(
            @PathVariable Long id,
            @RequestBody PredictionModel model) {
        PredictionModel updated = predictionService.updateModel(id, model);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/models")
    public ResponseEntity<Page<PredictionModel>> getModels(
            @RequestParam(required = false) Long tenantId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String modelType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdTime"));
        Page<PredictionModel> models = predictionService.getModels(tenantId, status, modelType, pageable);
        return ResponseEntity.ok(models);
    }

    @GetMapping("/models/{id}")
    public ResponseEntity<PredictionModel> getModelById(@PathVariable Long id) {
        PredictionModel model = predictionService.getModelById(id);
        if (model != null) {
            return ResponseEntity.ok(model);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/models/{id}")
    public ResponseEntity<Void> deleteModel(@PathVariable Long id) {
        predictionService.deleteModel(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/predict")
    public ResponseEntity<PredictionResult> predict(@RequestBody PredictionRequestDTO request) {
        PredictionResult result = predictionService.predict(request);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/results")
    public ResponseEntity<Page<PredictionResult>> getResults(
            @RequestParam(required = false) Long tenantId,
            @RequestParam(required = false) Long deviceId,
            @RequestParam(required = false) String riskLevel,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdTime"));
        Page<PredictionResult> results = predictionService.getResults(tenantId, deviceId, riskLevel, pageable);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/results/{id}")
    public ResponseEntity<PredictionResult> getResultById(@PathVariable Long id) {
        PredictionResult result = predictionService.getResultById(id);
        if (result != null) {
            return ResponseEntity.ok(result);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/results/device/{deviceId}")
    public ResponseEntity<List<PredictionResult>> getRecentResultsByDevice(@PathVariable Long deviceId) {
        List<PredictionResult> results = predictionService.getRecentResultsByDevice(deviceId);
        return ResponseEntity.ok(results);
    }
}