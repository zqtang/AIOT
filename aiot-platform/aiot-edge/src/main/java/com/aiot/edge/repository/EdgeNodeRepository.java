package com.aiot.edge.repository;

import com.aiot.edge.entity.EdgeNode;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EdgeNodeRepository extends JpaRepository<EdgeNode, Long> {

    Page<EdgeNode> findByTenantId(Long tenantId, Pageable pageable);

    Page<EdgeNode> findByStatus(String status, Pageable pageable);

    Page<EdgeNode> findByNodeType(String nodeType, Pageable pageable);

    EdgeNode findByNodeCode(String nodeCode);

    List<EdgeNode> findByStatusOrderByLastHeartbeatDesc(String status);

    List<EdgeNode> findByLastHeartbeatBefore(LocalDateTime time);

    List<EdgeNode> findBySyncStatus(String syncStatus);
}