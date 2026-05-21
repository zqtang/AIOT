package com.aiot.alarm.service.impl;

import com.aiot.alarm.dto.AlarmRuleCreateDTO;
import com.aiot.alarm.dto.AlarmRuleDetailDTO;
import com.aiot.alarm.dto.AlarmRecordDetailDTO;
import com.aiot.alarm.dto.AlarmStatisticsDTO;
import com.aiot.alarm.entity.AlarmRecord;
import com.aiot.alarm.entity.AlarmRule;
import com.aiot.alarm.mapper.AlarmRecordMapper;
import com.aiot.alarm.mapper.AlarmRuleMapper;
import com.aiot.alarm.service.AlarmService;
import com.aiot.common.core.exception.BusinessException;
import com.aiot.common.core.page.PageResult;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 告警服务实现类
 * 实现告警规则管理和告警处理业务逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AlarmServiceImpl implements AlarmService {
    
    private final AlarmRuleMapper alarmRuleMapper;
    private final AlarmRecordMapper alarmRecordMapper;
    
    /**
     * 条件类型映射
     */
    private static final Map<String, String> CONDITION_TYPE_MAP = new HashMap<>();
    static {
        CONDITION_TYPE_MAP.put("GT", "大于");
        CONDITION_TYPE_MAP.put("LT", "小于");
        CONDITION_TYPE_MAP.put("EQ", "等于");
        CONDITION_TYPE_MAP.put("NE", "不等于");
        CONDITION_TYPE_MAP.put("GE", "大于等于");
        CONDITION_TYPE_MAP.put("LE", "小于等于");
    }
    
    /**
     * 严重程度映射
     */
    private static final Map<String, String> SEVERITY_MAP = new HashMap<>();
    static {
        SEVERITY_MAP.put("INFO", "信息");
        SEVERITY_MAP.put("WARNING", "警告");
        SEVERITY_MAP.put("CRITICAL", "严重");
        SEVERITY_MAP.put("EMERGENCY", "紧急");
    }
    
    @Override
    @Transactional
    public Long createAlarmRule(AlarmRuleCreateDTO dto) {
        AlarmRule rule = new AlarmRule();
        rule.setRuleName(dto.getRuleName());
        rule.setDeviceGroupId(dto.getDeviceGroupId());
        rule.setMetricName(dto.getMetricName());
        rule.setConditionType(dto.getConditionType());
        rule.setThresholdValue(dto.getThresholdValue());
        rule.setSeverity(dto.getSeverity());
        rule.setMessageTemplate(dto.getMessageTemplate());
        rule.setEnabled(dto.getEnabled());
        rule.setSuppressDuration(dto.getSuppressDuration());
        
        alarmRuleMapper.insert(rule);
        log.info("创建告警规则成功: {}", rule.getRuleName());
        return rule.getId();
    }
    
    @Override
    @Transactional
    public void updateAlarmRule(Long id, AlarmRuleCreateDTO dto) {
        AlarmRule rule = alarmRuleMapper.selectById(id);
        if (rule == null) {
            throw new BusinessException("告警规则不存在");
        }
        
        rule.setRuleName(dto.getRuleName());
        rule.setDeviceGroupId(dto.getDeviceGroupId());
        rule.setMetricName(dto.getMetricName());
        rule.setConditionType(dto.getConditionType());
        rule.setThresholdValue(dto.getThresholdValue());
        rule.setSeverity(dto.getSeverity());
        rule.setMessageTemplate(dto.getMessageTemplate());
        rule.setEnabled(dto.getEnabled());
        rule.setSuppressDuration(dto.getSuppressDuration());
        
        alarmRuleMapper.updateById(rule);
        log.info("更新告警规则成功: {}", id);
    }
    
    @Override
    @Transactional
    public void deleteAlarmRule(Long id) {
        AlarmRule rule = alarmRuleMapper.selectById(id);
        if (rule == null) {
            throw new BusinessException("告警规则不存在");
        }
        
        alarmRuleMapper.deleteById(id);
        log.info("删除告警规则成功: {}", id);
    }
    
    @Override
    public AlarmRuleDetailDTO getAlarmRule(Long id) {
        AlarmRule rule = alarmRuleMapper.selectById(id);
        if (rule == null) {
            throw new BusinessException("告警规则不存在");
        }
        return convertToDetailDTO(rule);
    }
    
    @Override
    public PageResult<AlarmRuleDetailDTO> listAlarmRules(String ruleName, Integer enabled, Integer pageNum, Integer pageSize) {
        Page<AlarmRule> page = new Page<>(pageNum, pageSize);
        IPage<AlarmRule> resultPage = alarmRuleMapper.selectAlarmRulePage(page, ruleName, enabled);
        
        List<AlarmRuleDetailDTO> list = resultPage.getRecords().stream()
                .map(this::convertToDetailDTO)
                .collect(Collectors.toList());
        
        return PageResult.of(list, resultPage.getTotal(), pageNum.longValue(), pageSize.longValue());
    }
    
    @Override
    @Transactional
    public void triggerAlarm(String deviceId, String deviceName, String metricName, Double metricValue) {
        // 查询匹配的告警规则
        // 查询所有启用的告警规则，然后在内存中筛选匹配的指标
        List<AlarmRule> allRules = alarmRuleMapper.selectList(null);
        List<AlarmRule> rules = allRules.stream()
                .filter(rule -> rule.getMetricName().equals(metricName))
                .collect(Collectors.toList());
        
        for (AlarmRule rule : rules) {
            if (!rule.getEnabled().equals(1)) {
                continue;
            }
            
            // 检查条件是否满足
            if (checkCondition(metricValue, rule.getConditionType(), rule.getThresholdValue())) {
                // 检查告警抑制
                if (!isSuppressed(rule.getId(), deviceId)) {
                    // 创建告警记录
                    AlarmRecord record = new AlarmRecord();
                    record.setDeviceId(deviceId);
                    record.setDeviceName(deviceName);
                    record.setRuleId(rule.getId());
                    record.setRuleName(rule.getRuleName());
                    record.setMetricName(metricName);
                    record.setMetricValue(metricValue);
                    record.setThresholdValue(rule.getThresholdValue());
                    record.setSeverity(rule.getSeverity());
                    record.setMessage(formatMessage(rule.getMessageTemplate(), deviceName, metricName, metricValue));
                    record.setStatus("ACTIVE");
                    
                    alarmRecordMapper.insert(record);
                    
                    // 发送告警通知
                    // NotificationService.send(record);
                    
                    log.info("触发告警: {}, 设备: {}, 指标: {}, 值: {}", 
                            rule.getRuleName(), deviceName, metricName, metricValue);
                }
            }
        }
    }
    
    @Override
    public PageResult<AlarmRecordDetailDTO> listAlarmRecords(String deviceId, String severity, String status, Integer pageNum, Integer pageSize) {
        Page<AlarmRecord> page = new Page<>(pageNum, pageSize);
        IPage<AlarmRecord> resultPage = alarmRecordMapper.selectAlarmRecordPage(page, deviceId, severity, status);
        
        List<AlarmRecordDetailDTO> list = resultPage.getRecords().stream()
                .map(this::convertRecordToDetailDTO)
                .collect(Collectors.toList());
        
        return PageResult.of(list, resultPage.getTotal(), pageNum.longValue(), pageSize.longValue());
    }
    
    @Override
    @Transactional
    public void acknowledgeAlarm(Long id, Long userId) {
        AlarmRecord record = alarmRecordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException("告警记录不存在");
        }
        
        record.setStatus("ACKNOWLEDGED");
        record.setAcknowledgeTime(LocalDateTime.now());
        record.setAcknowledgeBy(userId);
        
        alarmRecordMapper.updateById(record);
        log.info("确认告警: {}, 用户: {}", id, userId);
    }
    
    @Override
    @Transactional
    public void clearAlarm(Long id) {
        AlarmRecord record = alarmRecordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException("告警记录不存在");
        }
        
        record.setStatus("CLEARED");
        record.setClearTime(LocalDateTime.now());
        
        alarmRecordMapper.updateById(record);
        log.info("清除告警: {}", id);
    }
    
    @Override
    public List<AlarmStatisticsDTO> getAlarmStatistics(Long startTime, Long endTime) {
        return alarmRecordMapper.selectAlarmStatistics(startTime, endTime);
    }
    
    /**
     * 检查条件是否满足
     */
    private boolean checkCondition(Double value, String conditionType, Double threshold) {
        return switch (conditionType) {
            case "GT" -> value > threshold;
            case "LT" -> value < threshold;
            case "EQ" -> value.equals(threshold);
            case "NE" -> !value.equals(threshold);
            case "GE" -> value >= threshold;
            case "LE" -> value <= threshold;
            default -> false;
        };
    }
    
    /**
     * 检查告警是否被抑制
     */
    private boolean isSuppressed(Long ruleId, String deviceId) {
        // 实现告警抑制逻辑
        return false;
    }
    
    /**
     * 格式化告警消息
     */
    private String formatMessage(String template, String deviceName, String metricName, Double metricValue) {
        if (template == null || template.isEmpty()) {
            return String.format("设备[%s]的[%s]指标告警，当前值: %s", deviceName, metricName, metricValue);
        }
        return template.replace("{deviceName}", deviceName)
                .replace("{metricName}", metricName)
                .replace("{metricValue}", String.valueOf(metricValue));
    }
    
    /**
     * 将告警规则实体转换为详情DTO
     */
    private AlarmRuleDetailDTO convertToDetailDTO(AlarmRule rule) {
        AlarmRuleDetailDTO dto = new AlarmRuleDetailDTO();
        dto.setId(rule.getId());
        dto.setRuleName(rule.getRuleName());
        dto.setDeviceGroupId(rule.getDeviceGroupId());
        dto.setMetricName(rule.getMetricName());
        dto.setConditionType(rule.getConditionType());
        dto.setConditionTypeText(CONDITION_TYPE_MAP.getOrDefault(rule.getConditionType(), rule.getConditionType()));
        dto.setThresholdValue(rule.getThresholdValue());
        dto.setSeverity(rule.getSeverity());
        dto.setSeverityText(SEVERITY_MAP.getOrDefault(rule.getSeverity(), rule.getSeverity()));
        dto.setMessageTemplate(rule.getMessageTemplate());
        dto.setEnabled(rule.getEnabled());
        dto.setSuppressDuration(rule.getSuppressDuration());
        dto.setCreateTime(rule.getCreateTime());
        dto.setUpdateTime(rule.getUpdateTime());
        return dto;
    }
    
    /**
     * 将告警记录实体转换为详情DTO
     */
    private AlarmRecordDetailDTO convertRecordToDetailDTO(AlarmRecord record) {
        AlarmRecordDetailDTO dto = new AlarmRecordDetailDTO();
        dto.setId(record.getId());
        dto.setDeviceId(record.getDeviceId());
        dto.setDeviceName(record.getDeviceName());
        dto.setRuleId(record.getRuleId());
        dto.setRuleName(record.getRuleName());
        dto.setMetricName(record.getMetricName());
        dto.setMetricValue(record.getMetricValue());
        dto.setThresholdValue(record.getThresholdValue());
        dto.setSeverity(record.getSeverity());
        dto.setSeverity(SEVERITY_MAP.getOrDefault(record.getSeverity(), record.getSeverity()));

        dto.setMessage(record.getMessage());
        dto.setStatus(record.getStatus());
        dto.setCreateTime(record.getCreateTime());
        return dto;
    }
}