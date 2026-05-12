package com.aiot.edge.repository;

import com.aiot.edge.entity.EdgeDataCache;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EdgeDataCacheRepository extends JpaRepository<EdgeDataCache, Long> {

    Page<EdgeDataCache> findByNodeId(Long nodeId, Pageable pageable);

    Page<EdgeDataCache> findByUploadStatus(String uploadStatus, Pageable pageable);

    List<EdgeDataCache> findByNodeIdAndUploadStatus(Long nodeId, String uploadStatus);

    List<EdgeDataCache> findByUploadStatusAndRetryCountLessThan(String uploadStatus, Integer retryCount);

    List<EdgeDataCache> findByDataTimeBetween(LocalDateTime start, LocalDateTime end);

    long countByNodeIdAndUploadStatus(Long nodeId, String uploadStatus);

    void deleteByUploadStatusAndUploadTimeBefore(String uploadStatus, LocalDateTime time);
}