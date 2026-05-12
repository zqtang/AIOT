package com.aiot.rule.service;

import com.aiot.rule.dto.RuleChainCreateDTO;
import com.aiot.rule.dto.RuleChainDetailDTO;
import com.aiot.common.core.page.PageResult;

import java.util.List;

/**
 * 规则链服务接口
 * 定义规则链管理业务逻辑
 */
public interface RuleChainService {
    
    /**
     * 创建规则链
     * @param dto 创建请求
     * @return 规则链ID
     */
    Long createRuleChain(RuleChainCreateDTO dto);
    
    /**
     * 更新规则链
     * @param id 规则链ID
     * @param dto 更新请求
     */
    void updateRuleChain(Long id, RuleChainCreateDTO dto);
    
    /**
     * 删除规则链
     * @param id 规则链ID
     */
    void deleteRuleChain(Long id);
    
    /**
     * 获取规则链详情
     * @param id 规则链ID
     * @return 规则链详情
     */
    RuleChainDetailDTO getRuleChain(Long id);
    
    /**
     * 查询规则链列表
     * @param chainName 规则链名称（模糊）
     * @param enabled 是否启用
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 规则链分页列表
     */
    PageResult<RuleChainDetailDTO> listRuleChains(String chainName, Integer enabled, Integer pageNum, Integer pageSize);
    
    /**
     * 部署规则链
     * @param id 规则链ID
     */
    void deployRuleChain(Long id);
    
    /**
     * 停止规则链
     * @param id 规则链ID
     */
    void stopRuleChain(Long id);
    
    /**
     * 执行规则链
     * @param chainId 规则链ID
     * @param inputData 输入数据
     */
    void executeRuleChain(Long chainId, Object inputData);
}