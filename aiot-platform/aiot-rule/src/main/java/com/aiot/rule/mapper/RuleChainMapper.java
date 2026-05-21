package com.aiot.rule.mapper;

import com.aiot.rule.entity.RuleChain;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;

/**
 * 规则链Mapper接口
 */
public interface RuleChainMapper extends BaseMapper<RuleChain> {
    
    /**
     * 分页查询规则链
     */
    IPage<RuleChain> selectRuleChainPage(Page<RuleChain> page, 
                                          @Param("chainName") String chainName, 
                                          @Param("enabled") Integer enabled);
}