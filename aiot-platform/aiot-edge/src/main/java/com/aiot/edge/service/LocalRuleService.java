package com.aiot.edge.service;

import com.aiot.edge.entity.LocalRule;
import com.aiot.edge.repository.LocalRuleRepository;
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
public class LocalRuleService {

    private final LocalRuleRepository localRuleRepository;

    public LocalRule createRule(LocalRule rule) {
        rule.setStatus("ENABLED");
        rule.setSyncStatus("PENDING");
        rule.setCreatedTime(LocalDateTime.now());
        rule.setUpdatedTime(LocalDateTime.now());
        return localRuleRepository.save(rule);
    }

    public LocalRule updateRule(Long id, LocalRule rule) {
        return localRuleRepository.findById(id)
                .map(existing -> {
                    existing.setRuleName(rule.getRuleName());
                    existing.setRuleType(rule.getRuleType());
                    existing.setRuleConfig(rule.getRuleConfig());
                    existing.setStatus(rule.getStatus());
                    existing.setSyncStatus("PENDING");
                    existing.setUpdatedTime(LocalDateTime.now());
                    return localRuleRepository.save(existing);
                })
                .orElse(null);
    }

    public Page<LocalRule> getRules(Long nodeId, String status, String syncStatus, Pageable pageable) {
        if (nodeId != null) {
            return localRuleRepository.findByNodeId(nodeId, pageable);
        }
        if (status != null && !status.isEmpty()) {
            return localRuleRepository.findByStatus(status, pageable);
        }
        if (syncStatus != null && !syncStatus.isEmpty()) {
            return localRuleRepository.findBySyncStatus(syncStatus, pageable);
        }
        return localRuleRepository.findAll(pageable);
    }

    public LocalRule getRuleById(Long id) {
        return localRuleRepository.findById(id).orElse(null);
    }

    public void deleteRule(Long id) {
        localRuleRepository.deleteById(id);
    }

    public List<LocalRule> getPendingSyncRules() {
        return localRuleRepository.findBySyncStatusOrderByUpdatedTimeDesc("PENDING");
    }

    public LocalRule updateSyncStatus(Long id, String syncStatus) {
        return localRuleRepository.findById(id)
                .map(rule -> {
                    rule.setSyncStatus(syncStatus);
                    rule.setLastSyncTime(LocalDateTime.now());
                    return localRuleRepository.save(rule);
                })
                .orElse(null);
    }

    public void syncRulesToNode(Long nodeId) {
        List<LocalRule> rules = localRuleRepository.findByNodeIdAndStatus(nodeId, "ENABLED");
        log.info("同步规则到边缘节点: nodeId={}, count={}", nodeId, rules.size());
        
        for (LocalRule rule : rules) {
            rule.setSyncStatus("SYNCED");
            rule.setLastSyncTime(LocalDateTime.now());
            localRuleRepository.save(rule);
        }
    }
}