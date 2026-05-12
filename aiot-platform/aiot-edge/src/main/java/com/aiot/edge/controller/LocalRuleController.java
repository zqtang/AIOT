package com.aiot.edge.controller;

import com.aiot.edge.entity.LocalRule;
import com.aiot.edge.service.LocalRuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/edge/rules")
@RequiredArgsConstructor
public class LocalRuleController {

    private final LocalRuleService localRuleService;

    @PostMapping
    public ResponseEntity<LocalRule> createRule(@RequestBody LocalRule rule) {
        LocalRule created = localRuleService.createRule(rule);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<LocalRule> updateRule(@PathVariable Long id, @RequestBody LocalRule rule) {
        LocalRule updated = localRuleService.updateRule(id, rule);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping
    public ResponseEntity<Page<LocalRule>> getRules(
            @RequestParam(required = false) Long nodeId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String syncStatus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdTime"));
        Page<LocalRule> rules = localRuleService.getRules(nodeId, status, syncStatus, pageable);
        return ResponseEntity.ok(rules);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LocalRule> getRuleById(@PathVariable Long id) {
        LocalRule rule = localRuleService.getRuleById(id);
        if (rule != null) {
            return ResponseEntity.ok(rule);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRule(@PathVariable Long id) {
        localRuleService.deleteRule(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/sync-status")
    public ResponseEntity<LocalRule> updateSyncStatus(
            @PathVariable Long id,
            @RequestParam String syncStatus) {
        LocalRule rule = localRuleService.updateSyncStatus(id, syncStatus);
        if (rule != null) {
            return ResponseEntity.ok(rule);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/node/{nodeId}/sync")
    public ResponseEntity<Void> syncRulesToNode(@PathVariable Long nodeId) {
        localRuleService.syncRulesToNode(nodeId);
        return ResponseEntity.ok().build();
    }
}