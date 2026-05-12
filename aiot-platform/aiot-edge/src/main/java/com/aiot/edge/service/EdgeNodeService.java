package com.aiot.edge.service;

import com.aiot.edge.entity.EdgeNode;
import com.aiot.edge.repository.EdgeNodeRepository;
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
public class EdgeNodeService {

    private final EdgeNodeRepository edgeNodeRepository;

    public EdgeNode createNode(EdgeNode node) {
        node.setStatus("OFFLINE");
        node.setSyncStatus("PENDING");
        node.setCreatedTime(LocalDateTime.now());
        node.setUpdatedTime(LocalDateTime.now());
        return edgeNodeRepository.save(node);
    }

    public EdgeNode updateNode(Long id, EdgeNode node) {
        return edgeNodeRepository.findById(id)
                .map(existing -> {
                    existing.setNodeName(node.getNodeName());
                    existing.setNodeType(node.getNodeType());
                    existing.setIpAddress(node.getIpAddress());
                    existing.setPort(node.getPort());
                    existing.setDescription(node.getDescription());
                    existing.setLocation(node.getLocation());
                    existing.setUpdatedTime(LocalDateTime.now());
                    return edgeNodeRepository.save(existing);
                })
                .orElse(null);
    }

    public Page<EdgeNode> getNodes(Long tenantId, String status, String nodeType, Pageable pageable) {
        if (status != null && !status.isEmpty()) {
            return edgeNodeRepository.findByStatus(status, pageable);
        }
        if (nodeType != null && !nodeType.isEmpty()) {
            return edgeNodeRepository.findByNodeType(nodeType, pageable);
        }
        return edgeNodeRepository.findByTenantId(tenantId, pageable);
    }

    public EdgeNode getNodeById(Long id) {
        return edgeNodeRepository.findById(id).orElse(null);
    }

    public EdgeNode getNodeByCode(String nodeCode) {
        return edgeNodeRepository.findByNodeCode(nodeCode);
    }

    public void deleteNode(Long id) {
        edgeNodeRepository.deleteById(id);
    }

    public EdgeNode heartbeat(String nodeCode) {
        EdgeNode node = edgeNodeRepository.findByNodeCode(nodeCode);
        if (node != null) {
            node.setLastHeartbeat(LocalDateTime.now());
            node.setStatus("ONLINE");
            edgeNodeRepository.save(node);
            log.info("边缘节点心跳: {}", nodeCode);
        }
        return node;
    }

    public void checkOfflineNodes() {
        LocalDateTime threshold = LocalDateTime.now().minusMinutes(5);
        List<EdgeNode> offlineNodes = edgeNodeRepository.findByLastHeartbeatBefore(threshold);
        
        for (EdgeNode node : offlineNodes) {
            if (!"OFFLINE".equals(node.getStatus())) {
                node.setStatus("OFFLINE");
                edgeNodeRepository.save(node);
                log.warn("边缘节点离线: {}", node.getNodeCode());
            }
        }
    }

    public EdgeNode updateSyncStatus(Long id, String syncStatus) {
        return edgeNodeRepository.findById(id)
                .map(node -> {
                    node.setSyncStatus(syncStatus);
                    node.setLastSyncTime(LocalDateTime.now());
                    return edgeNodeRepository.save(node);
                })
                .orElse(null);
    }
}