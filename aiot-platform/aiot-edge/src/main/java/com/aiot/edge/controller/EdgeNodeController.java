package com.aiot.edge.controller;

import com.aiot.edge.entity.EdgeNode;
import com.aiot.edge.service.EdgeNodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/edge/nodes")
@RequiredArgsConstructor
public class EdgeNodeController {

    private final EdgeNodeService edgeNodeService;

    @PostMapping
    public ResponseEntity<EdgeNode> createNode(@RequestBody EdgeNode node) {
        EdgeNode created = edgeNodeService.createNode(node);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EdgeNode> updateNode(@PathVariable Long id, @RequestBody EdgeNode node) {
        EdgeNode updated = edgeNodeService.updateNode(id, node);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping
    public ResponseEntity<Page<EdgeNode>> getNodes(
            @RequestParam(required = false) Long tenantId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String nodeType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdTime"));
        Page<EdgeNode> nodes = edgeNodeService.getNodes(tenantId, status, nodeType, pageable);
        return ResponseEntity.ok(nodes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EdgeNode> getNodeById(@PathVariable Long id) {
        EdgeNode node = edgeNodeService.getNodeById(id);
        if (node != null) {
            return ResponseEntity.ok(node);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNode(@PathVariable Long id) {
        edgeNodeService.deleteNode(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/heartbeat")
    public ResponseEntity<EdgeNode> heartbeat(@RequestParam String nodeCode) {
        EdgeNode node = edgeNodeService.heartbeat(nodeCode);
        if (node != null) {
            return ResponseEntity.ok(node);
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}/sync-status")
    public ResponseEntity<EdgeNode> updateSyncStatus(
            @PathVariable Long id,
            @RequestParam String syncStatus) {
        EdgeNode node = edgeNodeService.updateSyncStatus(id, syncStatus);
        if (node != null) {
            return ResponseEntity.ok(node);
        }
        return ResponseEntity.notFound().build();
    }
}