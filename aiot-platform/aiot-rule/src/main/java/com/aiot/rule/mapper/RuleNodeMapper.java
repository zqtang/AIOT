package com.aiot.rule.mapper;

import com.aiot.rule.entity.RuleNode;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 规则节点Mapper接口
 */
public interface RuleNodeMapper extends BaseMapper<RuleNode> {
    
    /**
     * 根据规则链ID删除节点
     */
    void deleteByChainId(@Param("chainId") Long chainId);
    
    /**
     * 根据规则链ID查询节点列表
     */
    List<RuleNode> selectByChainId(@Param("chainId") Long chainId);
}