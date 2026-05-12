package com.aiot.edge.service;

import com.aiot.edge.entity.EdgeDataCache;
import com.aiot.edge.repository.EdgeDataCacheRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DataSyncService {

    private final EdgeDataCacheRepository dataCacheRepository;

    public EdgeDataCache cacheData(EdgeDataCache cache) {
        cache.setUploadStatus("PENDING");
        cache.setRetryCount(0);
        cache.setDataTime(LocalDateTime.now());
        return dataCacheRepository.save(cache);
    }

    public Page<EdgeDataCache> getCachedData(Long nodeId, String uploadStatus, Pageable pageable) {
        if (nodeId != null) {
            return dataCacheRepository.findByNodeId(nodeId, pageable);
        }
        if (uploadStatus != null && !uploadStatus.isEmpty()) {
            return dataCacheRepository.findByUploadStatus(uploadStatus, pageable);
        }
        return dataCacheRepository.findAll(pageable);
    }

    public EdgeDataCache getCachedDataById(Long id) {
        return dataCacheRepository.findById(id).orElse(null);
    }

    public void deleteCachedData(Long id) {
        dataCacheRepository.deleteById(id);
    }

    public void uploadCachedData(Long nodeId) {
        List<EdgeDataCache> pendingData = dataCacheRepository.findByNodeIdAndUploadStatus(nodeId, "PENDING");
        
        for (EdgeDataCache data : pendingData) {
            try {
                boolean success = uploadToCloud(data);
                if (success) {
                    data.setUploadStatus("UPLOADED");
                    data.setUploadTime(LocalDateTime.now());
                } else {
                    data.setRetryCount(data.getRetryCount() + 1);
                    if (data.getRetryCount() >= 3) {
                        data.setUploadStatus("FAILED");
                    }
                }
                dataCacheRepository.save(data);
            } catch (Exception e) {
                log.error("上传缓存数据失败: id={}, error={}", data.getId(), e.getMessage());
                data.setRetryCount(data.getRetryCount() + 1);
                dataCacheRepository.save(data);
            }
        }
    }

    private boolean uploadToCloud(EdgeDataCache data) {
        log.info("上传数据到云端: nodeId={}, deviceId={}", data.getNodeId(), data.getDeviceId());
        return true;
    }

    public void retryFailedUploads() {
        List<EdgeDataCache> failedData = dataCacheRepository.findByUploadStatusAndRetryCountLessThan("FAILED", 5);
        
        for (EdgeDataCache data : failedData) {
            try {
                boolean success = uploadToCloud(data);
                if (success) {
                    data.setUploadStatus("UPLOADED");
                    data.setUploadTime(LocalDateTime.now());
                }
                dataCacheRepository.save(data);
            } catch (Exception e) {
                log.error("重试上传失败: id={}, error={}", data.getId(), e.getMessage());
            }
        }
    }

    public void cleanOldUploadedData(int retentionDays) {
        LocalDateTime threshold = LocalDateTime.now().minusDays(retentionDays);
        dataCacheRepository.deleteByUploadStatusAndUploadTimeBefore("UPLOADED", threshold);
        log.info("清理{}天前已上传的数据", retentionDays);
    }

    public long getPendingDataCount(Long nodeId) {
        return dataCacheRepository.countByNodeIdAndUploadStatus(nodeId, "PENDING");
    }
}