package com.aiot.rule.entity;

import com.aiot.common.core.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 规则节点实体类
 * 用于存储规则链中的节点信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("rule_node")
public class RuleNode extends BaseEntity {
    
    /**
     * 规则链ID
     */
    private Long chainId;
    
    /**
     * 节点名称
     */
    private String nodeName;
    
    /**
     * 节点类型：INPUT/LOGIC/OUTPUT/AI
     */
    private String nodeType;
    
    /**
     * 节点配置JSON
     */
    private String nodeConfig;
    
    /**
     * 节点位置X坐标
     */
    private Integer positionX;
    
    /**
     * 节点位置Y坐标
     */
    private Integer positionY;
    
    /**
     * 是否启用：0-禁用，1-启用
     */
    private Integer enabled;
}