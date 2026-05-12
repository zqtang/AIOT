package com.aiot.rule.entity;

import com.aiot.common.core.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 规则链实体类
 * 用于存储规则链配置信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("rule_chain")
public class RuleChain extends BaseEntity {
    
    /**
     * 规则链名称
     */
    private String chainName;
    
    /**
     * 规则链配置JSON
     */
    private String chainJson;
    
    /**
     * 是否启用：0-禁用，1-启用
     */
    private Integer enabled;
    
    /**
     * 规则链描述
     */
    private String description;
}