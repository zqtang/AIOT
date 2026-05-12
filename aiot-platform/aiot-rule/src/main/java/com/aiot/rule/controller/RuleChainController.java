package com.aiot.rule.controller;

import com.aiot.rule.dto.RuleChainCreateDTO;
import com.aiot.rule.dto.RuleChainDetailDTO;
import com.aiot.rule.service.RuleChainService;
import com.aiot.common.core.result.Result;
import com.aiot.common.core.page.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 规则链控制器
 * 提供规则链管理的RESTful API接口
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/rule")
@Tag(name = "规则链管理", description = "规则链的增删改查、部署和执行")
public class RuleChainController {
    
    private final RuleChainService ruleChainService;
    
    /**
     * 创建规则链
     */
    @PostMapping
    @Operation(summary = "创建规则链", description = "创建新规则链")
    public Result<Long> createRuleChain(@Valid @RequestBody RuleChainCreateDTO dto) {
        return Result.success(ruleChainService.createRuleChain(dto));
    }
    
    /**
     * 更新规则链
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新规则链", description = "更新规则链配置")
    public Result<Void> updateRuleChain(@PathVariable Long id, @Valid @RequestBody RuleChainCreateDTO dto) {
        ruleChainService.updateRuleChain(id, dto);
        return Result.success();
    }
    
    /**
     * 删除规则链
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除规则链", description = "删除指定规则链")
    public Result<Void> deleteRuleChain(@PathVariable Long id) {
        ruleChainService.deleteRuleChain(id);
        return Result.success();
    }
    
    /**
     * 获取规则链详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取规则链详情", description = "根据ID获取规则链详细信息")
    public Result<RuleChainDetailDTO> getRuleChain(@PathVariable Long id) {
        return Result.success(ruleChainService.getRuleChain(id));
    }
    
    /**
     * 查询规则链列表
     */
    @GetMapping
    @Operation(summary = "查询规则链列表", description = "分页查询规则链列表")
    public Result<PageResult<RuleChainDetailDTO>> listRuleChains(
            @RequestParam(required = false) String chainName,
            @RequestParam(required = false) Integer enabled,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(ruleChainService.listRuleChains(chainName, enabled, pageNum, pageSize));
    }
    
    /**
     * 部署规则链
     */
    @PostMapping("/{id}/deploy")
    @Operation(summary = "部署规则链", description = "部署并启用规则链")
    public Result<Void> deployRuleChain(@PathVariable Long id) {
        ruleChainService.deployRuleChain(id);
        return Result.success();
    }
    
    /**
     * 停止规则链
     */
    @PostMapping("/{id}/stop")
    @Operation(summary = "停止规则链", description = "停止规则链执行")
    public Result<Void> stopRuleChain(@PathVariable Long id) {
        ruleChainService.stopRuleChain(id);
        return Result.success();
    }
}