package com.aiot.rule.service.impl;

import com.aiot.rule.dto.RuleChainCreateDTO;
import com.aiot.rule.dto.RuleChainDetailDTO;
import com.aiot.rule.entity.RuleChain;
import com.aiot.rule.entity.RuleNode;
import com.aiot.rule.mapper.RuleChainMapper;
import com.aiot.rule.mapper.RuleNodeMapper;
import com.aiot.rule.service.RuleChainService;
import com.aiot.common.core.exception.BusinessException;
import com.aiot.common.core.page.PageResult;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 规则链服务实现类
 * 实现规则链管理业务逻辑，包括规则链CRUD和执行引擎
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RuleChainServiceImpl implements RuleChainService {
    
    private final RuleChainMapper ruleChainMapper;
    private final RuleNodeMapper ruleNodeMapper;
    private final ObjectMapper objectMapper;
    
    @Override
    @Transactional
    public Long createRuleChain(RuleChainCreateDTO dto) {
        RuleChain chain = new RuleChain();
        chain.setChainName(dto.getChainName());
        chain.setChainJson(dto.getChainJson());
        chain.setEnabled(dto.getEnabled());
        chain.setDescription(dto.getDescription());
        
        ruleChainMapper.insert(chain);
        log.info("创建规则链成功: {}", chain.getChainName());
        
        // 如果启用则部署
        if (dto.getEnabled() == 1) {
            deployRuleChain(chain.getId());
        }
        
        return chain.getId();
    }
    
    @Override
    @Transactional
    public void updateRuleChain(Long id, RuleChainCreateDTO dto) {
        RuleChain chain = ruleChainMapper.selectById(id);
        if (chain == null) {
            throw new BusinessException("规则链不存在");
        }
        
        boolean wasEnabled = chain.getEnabled() == 1;
        
        chain.setChainName(dto.getChainName());
        chain.setChainJson(dto.getChainJson());
        chain.setEnabled(dto.getEnabled());
        chain.setDescription(dto.getDescription());
        
        ruleChainMapper.updateById(chain);
        log.info("更新规则链成功: {}", id);
        
        // 如果状态变化，重新部署或停止
        if (wasEnabled && dto.getEnabled() == 0) {
            stopRuleChain(id);
        } else if (!wasEnabled && dto.getEnabled() == 1) {
            deployRuleChain(id);
        }
    }
    
    @Override
    @Transactional
    public void deleteRuleChain(Long id) {
        RuleChain chain = ruleChainMapper.selectById(id);
        if (chain == null) {
            throw new BusinessException("规则链不存在");
        }
        
        // 先停止规则链
        if (chain.getEnabled() == 1) {
            stopRuleChain(id);
        }
        
        // 删除规则链和关联节点
        ruleNodeMapper.deleteByChainId(id);
        ruleChainMapper.deleteById(id);
        
        log.info("删除规则链成功: {}", id);
    }
    
    @Override
    public RuleChainDetailDTO getRuleChain(Long id) {
        RuleChain chain = ruleChainMapper.selectById(id);
        if (chain == null) {
            throw new BusinessException("规则链不存在");
        }
        return convertToDetailDTO(chain);
    }
    
    @Override
    public PageResult<RuleChainDetailDTO> listRuleChains(String chainName, Integer enabled, Integer pageNum, Integer pageSize) {
        Page<RuleChain> page = new Page<>(pageNum, pageSize);
        IPage<RuleChain> resultPage = ruleChainMapper.selectRuleChainPage(page, chainName, enabled);
        
        List<RuleChainDetailDTO> list = resultPage.getRecords().stream()
                .map(this::convertToDetailDTO)
                .collect(Collectors.toList());
        
        return PageResult.of(list, resultPage.getTotal(), pageNum.longValue(), pageSize.longValue());
    }
    
    @Override
    public void deployRuleChain(Long id) {
        RuleChain chain = ruleChainMapper.selectById(id);
        if (chain == null) {
            throw new BusinessException("规则链不存在");
        }
        
        // 解析规则链配置
        try {
            Map<String, Object> chainConfig = objectMapper.readValue(
                    chain.getChainJson(), new TypeReference<Map<String, Object>>() {});
            
            // 注册规则链到执行引擎
            // RuleEngine.registerRuleChain(id, chainConfig);
            
            chain.setEnabled(1);
            ruleChainMapper.updateById(chain);
            
            log.info("部署规则链成功: {}", id);
        } catch (Exception e) {
            throw new BusinessException("规则链配置解析失败: " + e.getMessage());
        }
    }
    
    @Override
    public void stopRuleChain(Long id) {
        // 从执行引擎中移除规则链
        // RuleEngine.unregisterRuleChain(id);
        
        RuleChain chain = ruleChainMapper.selectById(id);
        if (chain != null) {
            chain.setEnabled(0);
            ruleChainMapper.updateById(chain);
        }
        
        log.info("停止规则链: {}", id);
    }
    
    @Override
    public void executeRuleChain(Long chainId, Object inputData) {
        // RuleEngine.execute(chainId, inputData);
        log.info("执行规则链: {}, 输入数据: {}", chainId, inputData);
    }
    
    /**
     * 将规则链实体转换为详情DTO
     */
    private RuleChainDetailDTO convertToDetailDTO(RuleChain chain) {
        RuleChainDetailDTO dto = new RuleChainDetailDTO();
        dto.setId(chain.getId());
        dto.setChainName(chain.getChainName());
        dto.setChainJson(chain.getChainJson());
        dto.setEnabled(chain.getEnabled());
        dto.setDescription(chain.getDescription());
        dto.setCreateTime(chain.getCreateTime());
        dto.setUpdateTime(chain.getUpdateTime());
        return dto;
    }
}