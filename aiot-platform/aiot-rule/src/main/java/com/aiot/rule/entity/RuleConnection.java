package com.aiot.rule.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 规则节点连接实体类
 * 用于存储节点之间的连接关系
 */
@Data
@TableName("rule_connection")
public class RuleConnection {
    
    /**
     * 源节点ID
     */
    private Long fromNodeId;
    
    /**
     * 目标节点ID
     */
    private Long toNodeId;
    
    /**
     * 连接类型（成功/失败/条件）
     */
    private String connectionType;
    
    /**
     * 条件表达式（可选）
     */
    private String condition;
}