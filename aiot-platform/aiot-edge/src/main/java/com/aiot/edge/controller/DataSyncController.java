package com.aiot.edge.controller;

import com.aiot.edge.entity.EdgeDataCache;
import com.aiot.edge.service.DataSyncService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/edge/sync")
@RequiredArgsConstructor
public class DataSyncController {

    private final DataSyncService dataSyncService;

    @PostMapping("/cache")
    public ResponseEntity<EdgeDataCache> cacheData(@RequestBody EdgeDataCache cache) {
        EdgeDataCache created = dataSyncService.cacheData(cache);
        return ResponseEntity.ok(created);
    }

    @GetMapping("/cache")
    public ResponseEntity<Page<EdgeDataCache>> getCachedData(
            @RequestParam(required = false) Long nodeId,
            @RequestParam(required = false) String uploadStatus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "dataTime"));
        Page<EdgeDataCache> cachedData = dataSyncService.getCachedData(nodeId, uploadStatus, pageable);
        return ResponseEntity.ok(cachedData);
    }

    @GetMapping("/cache/{id}")
    public ResponseEntity<EdgeDataCache> getCachedDataById(@PathVariable Long id) {
        EdgeDataCache cache = dataSyncService.getCachedDataById(id);
        if (cache != null) {
            return ResponseEntity.ok(cache);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/cache/{id}")
    public ResponseEntity<Void> deleteCachedData(@PathVariable Long id) {
        dataSyncService.deleteCachedData(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/upload/{nodeId}")
    public ResponseEntity<Void> uploadCachedData(@PathVariable Long nodeId) {
        dataSyncService.uploadCachedData(nodeId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/retry-failed")
    public ResponseEntity<Void> retryFailedUploads() {
        dataSyncService.retryFailedUploads();
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/clean")
    public ResponseEntity<Void> cleanOldData(@RequestParam(defaultValue = "30") int retentionDays) {
        dataSyncService.cleanOldUploadedData(retentionDays);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/pending-count/{nodeId}")
    public ResponseEntity<Map<String, Long>> getPendingCount(@PathVariable Long nodeId) {
        long count = dataSyncService.getPendingDataCount(nodeId);
        return ResponseEntity.ok(Map.of("pendingCount", count));
    }
}