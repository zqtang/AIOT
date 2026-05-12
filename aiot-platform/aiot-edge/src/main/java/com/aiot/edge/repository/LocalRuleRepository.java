package com.aiot.edge.repository;

import com.aiot.edge.entity.LocalRule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LocalRuleRepository extends JpaRepository<LocalRule, Long> {

    Page<LocalRule> findByNodeId(Long nodeId, Pageable pageable);

    Page<LocalRule> findByStatus(String status, Pageable pageable);

    Page<LocalRule> findBySyncStatus(String syncStatus, Pageable pageable);

    List<LocalRule> findByNodeIdAndStatus(Long nodeId, String status);

    List<LocalRule> findBySyncStatusOrderByUpdatedTimeDesc(String syncStatus);
}